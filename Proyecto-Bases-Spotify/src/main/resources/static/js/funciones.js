function initTipoUsuarioForm() {
    const radios = document.querySelectorAll('input[name="tipoUsuario"]');
    const seccionSuscripcion = document.getElementById('seccionSuscripcion');
    if (!radios.length || !seccionSuscripcion) return;

    function toggleSuscripcion() {
        const seleccionado = document.querySelector('input[name="tipoUsuario"]:checked');
        seccionSuscripcion.style.display = (seleccionado && seleccionado.value === 'PREMIUM') ? 'block' : 'none';
    }

    radios.forEach(r => r.addEventListener('change', toggleSuscripcion));
    toggleSuscripcion();
}

function initHomeCarousels() {
    document.querySelectorAll('.carousel-wrap').forEach(wrap => {
        const track = wrap.querySelector('.carousel-track');
        const btnLeft = wrap.querySelector('.carousel-btn-left');
        const btnRight = wrap.querySelector('.carousel-btn-right');
        if (!track) return;

        const scrollAmount = () => Math.min(track.clientWidth * 0.8, 300);

        if (btnLeft) {
            btnLeft.addEventListener('click', () => {
                track.scrollBy({ left: -scrollAmount(), behavior: 'smooth' });
            });
        }
        if (btnRight) {
            btnRight.addEventListener('click', () => {
                track.scrollBy({ left: scrollAmount(), behavior: 'smooth' });
            });
        }

        // Keyboard navigation support
        track.addEventListener('keydown', (e) => {
            if (e.key === 'ArrowLeft') {
                e.preventDefault();
                track.scrollBy({ left: -scrollAmount(), behavior: 'smooth' });
            } else if (e.key === 'ArrowRight') {
                e.preventDefault();
                track.scrollBy({ left: scrollAmount(), behavior: 'smooth' });
            }
        });
    });
}

// Play button on hover for song cards
function initSongCardPlayButtons() {
    document.querySelectorAll('.song-card .song-play-btn').forEach(btn => {
        btn.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            const card = this.closest('.song-card');
            const title = card.querySelector('.song-title')?.textContent || 'Canción';
            alert('🔊 Reproduciendo: ' + title + '\n(Preview de audio - integración con Deezer pendiente)');
            // Aquí iría la lógica para reproducir el preview real
        });
    });
}

function initTableSearch() {
    document.querySelectorAll('.js-table-search').forEach(input => {
        const tableId = input.getAttribute('data-target');
        const table = document.getElementById(tableId);
        if (!table) return;

        const tbody = table.querySelector('tbody');
        if (!tbody) return;

        // Buscar el contador asociado: dentro del mismo .table-toolbar que el input
        const toolbar = input.closest('.table-toolbar');
        const countEl = toolbar ? toolbar.querySelector('.table-count') : null;
        const label = input.getAttribute('data-label') || 'resultados';

        // Total real de filas (sin contar empty-state ni no-results)
        const totalRows = Array.from(tbody.querySelectorAll('tr'))
            .filter(r => r.id !== 'emptyRow' && !r.classList.contains('no-results-row')).length;

        input.addEventListener('input', () => {
            const term = input.value.trim().toLowerCase();
            const rows = tbody.querySelectorAll('tr');
            let visibleCount = 0;

            rows.forEach(row => {
                if (row.id === 'emptyRow' || row.classList.contains('no-results-row')) return;

                const text = row.textContent.toLowerCase();
                const matches = text.includes(term);
                row.classList.toggle('hidden-row', !matches);
                if (matches) visibleCount++;
            });

            // 🔥 Actualizar contador en tiempo real
            if (countEl) {
                countEl.textContent = term === ''
                    ? `${totalRows} ${label}`
                    : `${visibleCount} de ${totalRows} ${label}`;
            }

            // Mensaje de "sin resultados"
            let noResultsRow = tbody.querySelector('.no-results-row');
            if (visibleCount === 0 && term !== '') {
                if (!noResultsRow) {
                    noResultsRow = document.createElement('tr');
                    noResultsRow.className = 'no-results-row';
                    const colCount = table.querySelectorAll('thead th').length;
                    noResultsRow.innerHTML =
                        `<td colspan="${colCount}">
                            <div class="empty-state">
                                <div class="empty-state-icon"><i class="ti ti-search-off"></i></div>
                                <h3>Sin resultados</h3>
                                <p>No se encontró nada para "<span class="no-results-term"></span>".</p>
                            </div>
                        </td>`;
                    tbody.appendChild(noResultsRow);
                }
                noResultsRow.querySelector('.no-results-term').textContent = input.value;
                noResultsRow.style.display = '';
            } else if (noResultsRow) {
                noResultsRow.style.display = 'none';
            }
        });
    });
}

function initChipSelectValidation() {
    document.querySelectorAll('form[data-min-chips]').forEach(form => {
        let config;
        try {
            config = JSON.parse(form.getAttribute('data-min-chips'));
        } catch {
            return;
        }

        form.addEventListener('submit', (e) => {
            for (const [name, min] of Object.entries(config)) {
                const checked = form.querySelectorAll(`input[name="${name}"]:checked`);
                const container = form.querySelector(`input[name="${name}"]`)?.closest('.chip-select');

                if (checked.length < min) {
                    e.preventDefault();
                    if (container) {
                        container.classList.add('chip-select-error');
                        container.scrollIntoView({ behavior: 'smooth', block: 'center' });

                        // Quitar el error visual cuando seleccione algo
                        const removeError = () => {
                            const stillChecked = form.querySelectorAll(`input[name="${name}"]:checked`).length;
                            if (stillChecked >= min) {
                                container.classList.remove('chip-select-error');
                            }
                        };
                        container.addEventListener('change', removeError);
                    }
                    return; // detiene el submit en el primer error encontrado
                }
            }
        });
    });
}

function initAudioPlayers() {
    const players = document.querySelectorAll('.audio-player-mini');
    if (!players.length) return;

    let currentAudio = null;
    let currentPlayer = null;

    function formatTime(seconds) {
        if (!isFinite(seconds) || seconds < 0) seconds = 0;
        const mins = Math.floor(seconds / 60);
        const secs = Math.floor(seconds % 60);
        return mins + ':' + String(secs).padStart(2, '0');
    }

    function resetPlayer(player) {
        const btn = player.querySelector('.btn-play-audio');
        btn.classList.remove('is-playing');
        btn.querySelector('i').className = 'ti ti-player-play';
        player.querySelector('.audio-progress-fill').style.width = '0%';
        player.querySelector('.audio-progress-thumb').style.left = '0%';
        player.querySelector('.audio-time').textContent = '0:00';
    }

    players.forEach(player => {
        const url = player.getAttribute('data-audio');
        const btn = player.querySelector('.btn-play-audio');
        const bar = player.querySelector('.audio-progress-bar');
        const fill = player.querySelector('.audio-progress-fill');
        const thumb = player.querySelector('.audio-progress-thumb');
        const time = player.querySelector('.audio-time');
        let dragging = false;

        function ratioFromEvent(e) {
            const rect = bar.getBoundingClientRect();
            return Math.min(1, Math.max(0, (e.clientX - rect.left) / rect.width));
        }

        function setVisual(ratio) {
            fill.style.width = (ratio * 100) + '%';
            thumb.style.left = (ratio * 100) + '%';
        }

        btn.addEventListener('click', () => {
            if (currentPlayer === player && currentAudio) {
                if (currentAudio.paused) {
                    currentAudio.play();
                    btn.classList.add('is-playing');
                    btn.querySelector('i').className = 'ti ti-player-pause';
                } else {
                    currentAudio.pause();
                    btn.classList.remove('is-playing');
                    btn.querySelector('i').className = 'ti ti-player-play';
                }
                return;
            }

            if (currentAudio) {
                currentAudio.pause();
                if (currentPlayer) resetPlayer(currentPlayer);
            }

            currentAudio = new Audio(url);
            currentPlayer = player;
            currentAudio.play();
            btn.classList.add('is-playing');
            btn.querySelector('i').className = 'ti ti-player-pause';

            currentAudio.addEventListener('timeupdate', () => {
                if (dragging) return;
                const pct = currentAudio.duration ? currentAudio.currentTime / currentAudio.duration : 0;
                setVisual(pct);
                time.textContent = formatTime(currentAudio.currentTime);
            });

            currentAudio.addEventListener('ended', () => resetPlayer(player));
        });

        bar.addEventListener('pointerdown', (e) => {
            if (currentPlayer !== player || !currentAudio || !currentAudio.duration) return;
            dragging = true;
            bar.classList.add('dragging');
            bar.setPointerCapture(e.pointerId);
            setVisual(ratioFromEvent(e));
        });

        bar.addEventListener('pointermove', (e) => {
            if (!dragging) return;
            const ratio = ratioFromEvent(e);
            setVisual(ratio);
            time.textContent = formatTime(ratio * currentAudio.duration);
        });

        bar.addEventListener('pointerup', (e) => {
            if (!dragging) return;
            dragging = false;
            bar.classList.remove('dragging');
            currentAudio.currentTime = ratioFromEvent(e) * currentAudio.duration;
        });

        bar.addEventListener('pointercancel', () => {
            dragging = false;
            bar.classList.remove('dragging');
        });
    });
}

function initDuracionAutoDetect() {
    const inputUrl = document.getElementById('audioUrl');
    const inputDuracion = document.getElementById('duracion');
    const display = document.getElementById('duracionDisplay');
    if (!inputUrl || !inputDuracion) return;

    function formatTime(seconds) {
        const mins = Math.floor(seconds / 60);
        const secs = Math.floor(seconds % 60);
        return mins + ':' + String(secs).padStart(2, '0');
    }

    inputUrl.addEventListener('blur', () => {
        const url = inputUrl.value.trim();
        if (!url) return;

        if (display) display.innerHTML = '<i class="ti ti-loader-2"></i> Detectando duración...';

        const audioTemp = new Audio();
        audioTemp.preload = 'metadata';

        audioTemp.addEventListener('loadedmetadata', () => {
            if (isFinite(audioTemp.duration) && audioTemp.duration > 0) {
                const segundos = Math.floor(audioTemp.duration);
                inputDuracion.value = segundos;
                if (display) {
                    display.innerHTML = '<i class="ti ti-clock"></i> Duración detectada: '
                        + formatTime(segundos) + ' (' + segundos + ' seg)';
                }
            }
        });

        audioTemp.addEventListener('error', () => {
            if (display) display.innerHTML = '<i class="ti ti-alert-circle"></i> No se pudo detectar la duración para esta URL.';
        });

        audioTemp.src = url;
    });
}

document.addEventListener('DOMContentLoaded', function () {
    initTipoUsuarioForm();
    initHomeCarousels();
    initSongCardPlayButtons();
    initTableSearch();
    initChipSelectValidation();
    initAudioPlayers();
    initDuracionAutoDetect();
});