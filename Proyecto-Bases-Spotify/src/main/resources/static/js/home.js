'use strict';
// ── State ─────────────────────────────────────────────────────
const audio = document.getElementById('audioPlayer');
const miniPlayer = document.getElementById('miniPlayer');
window.queue = [];
window.currentIdx = 0;
Object.defineProperty(window, 'playTrack', {value: playTrack, writable: false});
let isShuffled = false;
let isRepeating = false;
let shuffledOrder = [];

// ── Topbar gradient on scroll ────────────────────────────────
const mainEl = document.getElementById('mainContent');
const topbarEl = document.getElementById('spTopbar');

if (mainEl && topbarEl) {
    mainEl.addEventListener('scroll', () => {
        const opacity = Math.min(mainEl.scrollTop / 240, 1);
        topbarEl.style.background = `rgba(18,18,18,${opacity})`;
    });
}

// ── Time format ──────────────────────────────────────────────
function fmt(s) {
    s = Math.floor(s || 0);
    return Math.floor(s / 60) + ':' + String(s % 60).padStart(2, '0');
}

// ── Play track ───────────────────────────────────────────────
function playTrack(track, idx) {
    console.log('▶️ Reproduciendo:', track.title);
    if (idx !== undefined)
        currentIdx = idx;
    if (!track || !track.preview) {
        console.warn('⚠️ No hay preview disponible');
        return;
    }

    audio.src = track.preview;
    const volFill = document.getElementById('volumeFill');
    audio.volume = parseFloat(volFill ? volFill.style.width : '70') / 100 || 0.7;
    audio.play().catch(err => {
        console.error('❌ Error al reproducir:', err.message, 'URL:', track.preview);
    });

    miniPlayer.classList.add('show');

    const cover = document.getElementById('miniCover');
    const title = document.getElementById('miniTitle');
    const artist = document.getElementById('miniArtist');
    const playIcon = document.getElementById('playIcon');
    if (cover)
        cover.src = track.cover || '';
    if (title)
        title.textContent = track.title;
    if (artist)
        artist.textContent = track.artist;
    if (playIcon)
        playIcon.className = 'ti ti-player-pause-filled';
}

// ── Controls ─────────────────────────────────────────────────
const ctrlPlay = document.getElementById('ctrlPlay');
const playIcon = document.getElementById('playIcon');

if (ctrlPlay) {
    ctrlPlay.addEventListener('click', () => {
        if (!audio.src) {
            if (queue.length > 0) {
                playTrack(queue[0], 0);
            }
            return;
        }
        if (audio.paused) {
            audio.play();
            if (playIcon)
                playIcon.className = 'ti ti-player-pause-filled';
            miniPlayer.classList.add('show');
        } else {
            audio.pause();
            if (playIcon)
                playIcon.className = 'ti ti-player-play-filled';
        }
    });
}

const ctrlNext = document.getElementById('ctrlNext');
if (ctrlNext) {
    ctrlNext.addEventListener('click', async () => {
        if (!queue.length)
            return;

        try {
            const token = document.cookie.split(';')
                    .find(c => c.trim().startsWith('XSRF-TOKEN='))?.split('=')[1];
            const resp = await fetch('/cliente/saltar', {
                method: 'POST',
                headers: {'X-XSRF-TOKEN': token || ''}
            });
            const data = await resp.json();

            if (data.limitado) {
                mostrarModalSaltos();
                return;
            }
        } catch (e) {
        }

        let next;
        if (isShuffled) {
            const idx = shuffledOrder.indexOf(currentIdx);
            next = shuffledOrder[(idx + 1) % shuffledOrder.length];
        } else {
            next = (currentIdx + 1) % queue.length;
        }
        playTrack(queue[next], next);

        const idCancion = queue[next]?.idCancion;
        if (idCancion) {
            const token = document.cookie.split(';')
                    .find(c => c.trim().startsWith('XSRF-TOKEN='))?.split('=')[1];
            fetch('/cliente/reproduccion/' + idCancion, {
                method: 'POST',
                headers: {'X-XSRF-TOKEN': token || ''}
            });
        }
    });
}

const ctrlPrev = document.getElementById('ctrlPrev');
if (ctrlPrev) {
    ctrlPrev.addEventListener('click', () => {
        if (!queue.length)
            return;
        if (audio.currentTime > 3) {
            audio.currentTime = 0;
            return;
        }
        let prev;
        if (isShuffled) {
            const idx = shuffledOrder.indexOf(currentIdx);
            prev = shuffledOrder[(idx - 1 + shuffledOrder.length) % shuffledOrder.length];
        } else {
            prev = (currentIdx - 1 + queue.length) % queue.length;
        }
        playTrack(queue[prev], prev);

        const idCancion = queue[prev]?.idCancion;
        if (idCancion) {
            const token = document.cookie.split(';')
                    .find(c => c.trim().startsWith('XSRF-TOKEN='))?.split('=')[1];
            fetch('/cliente/reproduccion/' + idCancion, {
                method: 'POST',
                headers: {'X-XSRF-TOKEN': token || ''}
            });
        }
    });
}

const ctrlShuffle = document.getElementById('ctrlShuffle');
if (ctrlShuffle) {
    ctrlShuffle.addEventListener('click', function () {
        isShuffled = !isShuffled;
        this.classList.toggle('active', isShuffled);
        if (isShuffled) {
            shuffledOrder = [...Array(queue.length).keys()].sort(() => Math.random() - 0.5);
        }
    });
}

let repeatMode = 0;

const ctrlRepeat = document.getElementById('ctrlRepeat');
if (ctrlRepeat) {
    ctrlRepeat.addEventListener('click', function () {
        repeatMode = (repeatMode + 1) % 3;

        if (repeatMode === 0) {
            this.classList.remove('active');
            this.innerHTML = '<i class="ti ti-repeat"></i>';
            isRepeating = false;
        } else if (repeatMode === 1) {
            this.classList.add('active');
            this.innerHTML = '<i class="ti ti-repeat"></i>';
            isRepeating = false;
        } else {
            this.classList.add('active');
            this.innerHTML = '<i class="ti ti-repeat" style="position:relative;"></i><span style="position:absolute;font-size:9px;font-weight:800;line-height:1;">1</span>';
            isRepeating = true;
        }
    });
}

if (audio) {
    audio.addEventListener('ended', () => {
        if (repeatMode === 2) {
            audio.currentTime = 0;
            audio.play();
            const idCancion = queue[currentIdx]?.idCancion;
            if (idCancion) {
                const token = document.cookie.split(';')
                        .find(c => c.trim().startsWith('XSRF-TOKEN='))?.split('=')[1];
                fetch('/cliente/reproduccion/' + idCancion, {
                    method: 'POST',
                    headers: {'X-XSRF-TOKEN': token || ''}
                });
            }
            return;
        }

        if (repeatMode === 0) {
            if (playIcon)
                playIcon.className = 'ti ti-player-play-filled';
            return;
        }

        let next;
        if (isShuffled) {
            const idx = shuffledOrder.indexOf(currentIdx);
            next = shuffledOrder[(idx + 1) % shuffledOrder.length];
        } else {
            next = (currentIdx + 1) % queue.length;
        }
        playTrack(queue[next], next);

        const idCancion = queue[next]?.idCancion;
        if (idCancion) {
            const token = document.cookie.split(';')
                    .find(c => c.trim().startsWith('XSRF-TOKEN='))?.split('=')[1];
            fetch('/cliente/reproduccion/' + idCancion, {
                method: 'POST',
                headers: {'X-XSRF-TOKEN': token || ''}
            });
        }
    });

    audio.addEventListener('timeupdate', () => {
        if (!audio.duration)
            return;
        const pct = audio.currentTime / audio.duration * 100;
        const progressFill = document.getElementById('progressFill');
        const miniCurrent = document.getElementById('miniCurrent');
        const miniDuration = document.getElementById('miniDuration');
        if (progressFill)
            progressFill.style.width = pct + '%';
        if (miniCurrent)
            miniCurrent.textContent = fmt(audio.currentTime);
        if (miniDuration)
            miniDuration.textContent = fmt(audio.duration);
    });

    audio.addEventListener('pause', () => {
        if (queue.length === 0 && audio.currentTime === 0) {
            miniPlayer.classList.remove('show');
        }
    });
}

const progressBar = document.getElementById('progressBar');
if (progressBar) {
    progressBar.addEventListener('click', e => {
        const r = progressBar.getBoundingClientRect();
        const pct = (e.clientX - r.left) / r.width;
        audio.currentTime = pct * (audio.duration || 30);
    });
}

// ── Volume ────────────────────────────────────────────────────
const vBar = document.getElementById('volumeBar');
const vFill = document.getElementById('volumeFill');
if (vBar && vFill) {
    vBar.addEventListener('click', e => {
        const r = vBar.getBoundingClientRect();
        const pct = Math.max(0, Math.min(1, (e.clientX - r.left) / r.width));
        vFill.style.width = (pct * 100) + '%';
        audio.volume = pct;
    });
}

// ── Build card HTML ──────────────────────────────────────────
function esc(s) {
    return (s || '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}

function buildSongCard(track, globalIdx, localQueue, position) {
    const card = document.createElement('div');
    card.className = 'song-card';
    if (track.idCancion)
        card.dataset.idCancion = track.idCancion;
    const hasCover = !!track.cover;
    card.innerHTML =
            '<div class="song-cover" style="position:relative;' +
            (hasCover ? 'background-image:url(\'' + esc(track.cover) + '\');background-size:cover;background-position:center;' : '') + '">' +
            (position !== undefined ? '<span style="position:absolute;top:6px;left:6px;z-index:2;background:rgba(0,0,0,.75);color:var(--green);font-size:11px;font-weight:800;padding:2px 8px;border-radius:20px;">#' + position + '</span>' : '') +
            (!hasCover ? '<i class="ti ti-disc"></i>' : '') +
            '<span class="song-play-btn"><i class="ti ti-player-play-filled"></i></span>' +
            '</div>' +
            '<span class="song-title">' + esc(track.title) + '</span>' +
            '<span class="song-meta">' + esc(track.artist) + '</span>';

    const playBtn = card.querySelector('.song-play-btn');
    function doPlay(e) {
        if (e)
            e.stopPropagation();
        queue = localQueue;
        currentIdx = globalIdx;
        shuffledOrder = [...Array(queue.length).keys()].sort(() => Math.random() - 0.5);
        playTrack(queue[globalIdx], globalIdx);
        miniPlayer.classList.add('show');

        // Registrar reproducción
        const idCancion = card.dataset.idCancion;
        if (idCancion) {
            const token = document.cookie.split(';')
                    .find(c => c.trim().startsWith('XSRF-TOKEN='))?.split('=')[1];
            fetch('/cliente/reproduccion/' + idCancion, {
                method: 'POST',
                headers: {'X-XSRF-TOKEN': token || ''}
            });
        }
    }

    if (playBtn)
        playBtn.addEventListener('click', doPlay);
    card.addEventListener('click', doPlay);
    return card;
}
// ── Load Deezer section ──────────────────────────────────────
const urlBuscarDeezer = document.querySelector('meta[name="deezer-url"]')?.getAttribute('content') || '/cliente/playlists/buscar-canciones';

async function loadSection(query, trackEl, btnL, btnR) {
    if (!trackEl)
        return;
    try {
        trackEl.innerHTML = '';
        for (let i = 0; i < 8; i++) {
            const skeleton = document.createElement('div');
            skeleton.className = 'song-card skeleton-card';
            skeleton.innerHTML =
                    '<div class="song-cover skeleton-box"></div>' +
                    '<div class="skeleton-line" style="width:75%;height:13px;margin-top:2px;"></div>' +
                    '<div class="skeleton-line" style="width:55%;height:11px;"></div>';
            trackEl.appendChild(skeleton);
        }

        const queries = Array.isArray(query) ? query : [query];
        const allResults = [];

        for (const q of queries) {
            const resp = await fetch(urlBuscarDeezer + '?q=' + encodeURIComponent(q));
            if (!resp.ok)
                continue;
            const items = await resp.json();
            allResults.push(...items);
        }

        const unique = [];
        const seen = new Set();
        for (const item of allResults) {
            const key = item.id || (item.title + item.artist?.name);
            if (!seen.has(key)) {
                seen.add(key);
                unique.push(item);
            }
        }

        unique.sort(() => Math.random() - 0.5);

        let tracks = unique.slice(0, 14).map(s => ({
                title: s.title || '',
                artist: s.artist ? s.artist.name : '',
                cover: s.album ? (s.album.cover_medium || s.album.cover_small || '') : '',
                preview: s.preview || ''
            }));

        if (tracks.length === 0) {
            const fallbackResp = await fetch(urlBuscarDeezer + '?q=reggaeton');
            const fallbackItems = await fallbackResp.json();
            tracks = fallbackItems.slice(0, 14).map(s => ({
                    title: s.title || '',
                    artist: s.artist ? s.artist.name : '',
                    cover: s.album ? (s.album.cover_medium || s.album.cover_small || '') : '',
                    preview: s.preview || ''
                }));
        }

        trackEl.innerHTML = '';
        tracks.forEach((t, i) => {
            trackEl.appendChild(buildSongCard(t, i, tracks));
        });

        if (btnL && btnR) {
            const amt = () => Math.min(trackEl.clientWidth * 0.75, 600);
            btnL.addEventListener('click', () => trackEl.scrollBy({left: -amt(), behavior: 'smooth'}));
            btnR.addEventListener('click', () => trackEl.scrollBy({left: amt(), behavior: 'smooth'}));
        }
    } catch (err) {
        console.error('Deezer error para query "' + query + '":', err);
        trackEl.innerHTML = '<p style="color:var(--sp-sub);padding:16px;font-size:13px;">No se pudo cargar contenido.</p>';
    }
}

// ── Carousel arrows for DB carousels ────────────────────────
document.querySelectorAll('.carousel-wrap').forEach(wrap => {
    const track = wrap.querySelector('.carousel-track');
    const btnL = wrap.querySelector('.carousel-btn-left');
    const btnR = wrap.querySelector('.carousel-btn-right');
    if (!track || !btnL || !btnR)
        return;
    const amt = () => Math.min(track.clientWidth * 0.75, 600);
    btnL.addEventListener('click', () => track.scrollBy({left: -amt(), behavior: 'smooth'}));
    btnR.addEventListener('click', () => track.scrollBy({left: amt(), behavior: 'smooth'}));
});

// ── Search ────────────────────────────────────────────────────
window.searchDeezer = async function (q) {
    let section = document.getElementById('searchSection');
    if (!section) {
        section = document.createElement('div');
        section.id = 'searchSection';
        const searchBar = document.querySelector('.sp-search');
        if (searchBar) {
            searchBar.insertAdjacentElement('afterend', section);
        }
    }
    section.innerHTML =
            '<div class="home-row-header">' +
            '<span class="home-section-title">Resultados para "' + esc(q) + '"</span>' +
            '<span class="home-see-all" onclick="document.getElementById(\'searchSection\').remove()" style="cursor:pointer;">Cerrar</span>' +
            '</div>' +
            '<div class="carousel-wrap">' +
            '<button class="carousel-btn carousel-btn-left" id="searchBtnL"><i class="ti ti-chevron-left"></i></button>' +
            '<div class="carousel-track" id="searchTrack">' +
            '<p style="color:var(--sp-sub);font-size:13px;padding:8px;">Buscando...</p>' +
            '</div>' +
            '<button class="carousel-btn carousel-btn-right" id="searchBtnR"><i class="ti ti-chevron-right"></i></button>' +
            '</div>';

    const track = document.getElementById('searchTrack');
    const btnL = document.getElementById('searchBtnL');
    const btnR = document.getElementById('searchBtnR');

    if (btnL && btnR && track) {
        const amt = () => Math.min(track.clientWidth * 0.75, 600);
        btnL.addEventListener('click', () => track.scrollBy({left: -amt(), behavior: 'smooth'}));
        btnR.addEventListener('click', () => track.scrollBy({left: amt(), behavior: 'smooth'}));
    }

    try {
        const resp = await fetch(urlBuscarDeezer + '?q=' + encodeURIComponent(q));
        const items = await resp.json();
        const tracks = items.slice(0, 20).map(s => ({
                title: s.title || '',
                artist: s.artist ? s.artist.name : '',
                cover: s.album ? (s.album.cover_medium || '') : '',
                preview: s.preview || ''
            }));
        if (track) {
            track.innerHTML = '';
            tracks.forEach((t, i) => track.appendChild(buildSongCard(t, i, tracks)));
            if (!tracks.length)
                track.innerHTML = '<p style="color:var(--sp-sub);padding:8px;">Sin resultados.</p>';
        }
    } catch (e) {
        if (track)
            track.innerHTML = '<p style="color:var(--sp-sub);padding:8px;">Error al buscar.</p>';
    }
};

// ── Cargar todas las secciones ──────────────────────────────
const SECCIONES = [
    {id: 'dz1Track', query: 'pop hits', btnL: 'dz1BtnL', btnR: 'dz1BtnR', delay: 100},
    {id: 'dz2Track', query: ['reggaeton', 'trap latino', 'urbano', 'dembow'], btnL: 'dz2BtnL', btnR: 'dz2BtnR', delay: 300},
    {id: 'dz3Track', query: 'rock', btnL: 'dz3BtnL', btnR: 'dz3BtnR', delay: 500},
    {id: 'dz4Track', query: 'new releases', btnL: 'dz4BtnL', btnR: 'dz4BtnR', delay: 700},
    {id: 'dz5Track', query: 'latin music', btnL: 'dz5BtnL', btnR: 'dz5BtnR', delay: 900},
    {id: 'dz6Track', query: 'viral hits', btnL: 'dz6BtnL', btnR: 'dz6BtnR', delay: 1100},
    {id: 'dz7Track', query: 'bad bunny', btnL: 'dz7BtnL', btnR: 'dz7BtnR', delay: 1300},
    {id: 'dz8Track', query: 'taylor swift', btnL: 'dz8BtnL', btnR: 'dz8BtnR', delay: 1500},
    {id: 'dz9Track', query: 'feid', btnL: 'dz9BtnL', btnR: 'dz9BtnR', delay: 1700},
];

function cargarSeccion(config) {
    const trackEl = document.getElementById(config.id);
    const btnL = document.getElementById(config.btnL);
    const btnR = document.getElementById(config.btnR);
    if (trackEl) {
        setTimeout(() => {
            loadSection(config.query, trackEl, btnL, btnR);
        }, config.delay || 100);
    } else {
        console.warn('⚠️ Elemento no encontrado:', config.id);
    }
}

// ── Init ──────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {

    // ── Carrusel canciones BD ────────────────────────────────
    const dbTrack = document.getElementById('dbTrack');
    const dbBtnL = document.getElementById('dbBtnL');
    const dbBtnR = document.getElementById('dbBtnR');

    if (dbTrack) {
        const cards = Array.from(dbTrack.querySelectorAll('.song-card'));
        const dbQueue = cards.map(c => ({
                title: c.dataset.title || '',
                artist: c.dataset.artist || '',
                cover: c.dataset.cover || '',
                preview: c.dataset.preview || '',
                idCancion: c.dataset.idCancion || ''
            }));

        dbTrack.innerHTML = '';
        dbQueue.forEach((t, i) => dbTrack.appendChild(buildSongCard(t, i, dbQueue)));

        if (dbBtnL && dbBtnR) {
            const amt = () => Math.min(dbTrack.clientWidth * 0.75, 600);
            dbBtnL.addEventListener('click', () => dbTrack.scrollBy({left: -amt(), behavior: 'smooth'}));
            dbBtnR.addEventListener('click', () => dbTrack.scrollBy({left: amt(), behavior: 'smooth'}));
        }
    }

    // ── Carrusel artistas ────────────────────────────────────
    const artistasTrack = document.getElementById('trackArtistas');
    const artistasBtnL = document.getElementById('artistasBtnL');
    const artistasBtnR = document.getElementById('artistasBtnR');

    if (artistasTrack && artistasBtnL && artistasBtnR) {
        const amt = () => Math.min(artistasTrack.clientWidth * 0.75, 600);
        artistasBtnL.addEventListener('click', () => artistasTrack.scrollBy({left: -amt(), behavior: 'smooth'}));
        artistasBtnR.addEventListener('click', () => artistasTrack.scrollBy({left: amt(), behavior: 'smooth'}));
    }

    // ── Carrusel Top Canciones ───────────────────────────────
    const topTrack = document.getElementById('topTrack');
    const topBtnL = document.getElementById('topBtnL');
    const topBtnR = document.getElementById('topBtnR');

    if (topTrack) {
        const cards = Array.from(topTrack.querySelectorAll('.song-card'));
        const topQueue = cards.map(c => ({
                title: c.dataset.title || '',
                artist: c.dataset.artist || '',
                cover: c.dataset.cover || '',
                preview: c.dataset.preview || '',
                idCancion: c.dataset.idCancion || ''
            }));

        topTrack.innerHTML = '';
        topQueue.forEach((t, i) => topTrack.appendChild(buildSongCard(t, i, topQueue, i + 1)));

        if (topBtnL && topBtnR) {
            const amt = () => Math.min(topTrack.clientWidth * 0.75, 600);
            topBtnL.addEventListener('click', () => topTrack.scrollBy({left: -amt(), behavior: 'smooth'}));
            topBtnR.addEventListener('click', () => topTrack.scrollBy({left: amt(), behavior: 'smooth'}));
        }
    }

    // ── Carrusel álbumes ────────────────────────────────────────
    // ── Carrusel álbumes ────────────────────────────────────────
    const trackAlbumes = document.getElementById('trackAlbumes');
    const albumesBtnL = document.getElementById('albumesBtnL');
    const albumesBtnR = document.getElementById('albumesBtnR');

    if (trackAlbumes && albumesBtnL && albumesBtnR) {
        const amt = () => Math.min(trackAlbumes.clientWidth * 0.75, 600);
        albumesBtnL.addEventListener('click', () => trackAlbumes.scrollBy({left: -amt(), behavior: 'smooth'}));
        albumesBtnR.addEventListener('click', () => trackAlbumes.scrollBy({left: amt(), behavior: 'smooth'}));
    }

    // Click en card de álbum del home
    trackAlbumes?.querySelectorAll('.song-card').forEach(card => {
        card.addEventListener('click', e => {
            if (e.target.closest('.song-play-btn'))
                return;
            const href = card.dataset.href;
            if (href)
                window.location.href = href;
        });
    });

    console.log('🎵 Cargando secciones del home...');
    SECCIONES.forEach(cargarSeccion);
    console.log('✅ ' + SECCIONES.length + ' secciones cargando...');
});

window.setQueueAndPlay = function (newQueue, idx) {
    queue = newQueue;
    currentIdx = idx;
    shuffledOrder = [...Array(queue.length).keys()].sort(() => Math.random() - 0.5);
    playTrack(queue[idx], idx);
    miniPlayer.classList.add('show');

    // Registrar reproducción inicial
    const idCancion = queue[idx]?.idCancion;
    if (idCancion) {
        const token = document.cookie.split(';')
                .find(c => c.trim().startsWith('XSRF-TOKEN='))?.split('=')[1];
        fetch('/cliente/reproduccion/' + idCancion, {
            method: 'POST',
            headers: {'X-XSRF-TOKEN': token || ''}
        });
    }
};

function mostrarModalSaltos() {
    let modal = document.getElementById('modalSaltosAgotados');
    if (!modal) {
        modal = document.createElement('div');
        modal.id = 'modalSaltosAgotados';
        modal.className = 'sp-modal-overlay';
        modal.innerHTML = `
            <div class="sp-modal">
                <div class="sp-modal-icon"><i class="ti ti-player-skip-forward-filled"></i></div>
                <h2 class="sp-modal-title">¡Sin saltos disponibles!</h2>
                <p class="sp-modal-body">
                    Como usuario <strong>Free</strong>, tenés un límite de saltos por sesión.<br>
                    Upgrade a <strong>Premium</strong> para saltar canciones ilimitadamente
                    y disfrutar sin restricciones.
                </p>
                <div class="sp-modal-actions">
                    <a href="/cliente/suscripciones/" class="btn btn-primary">
                        <i class="ti ti-star"></i> Ver planes Premium
                    </a>
                    <button class="btn btn-secondary" onclick="document.getElementById('modalSaltosAgotados').classList.remove('show')">
                        Entendido
                    </button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
    }
    modal.classList.add('show');
    modal.addEventListener('click', (e) => {
        if (e.target === modal)
            modal.classList.remove('show');
    });
}