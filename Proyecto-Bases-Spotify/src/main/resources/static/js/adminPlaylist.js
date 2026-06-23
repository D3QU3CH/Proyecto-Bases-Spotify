document.addEventListener('DOMContentLoaded', () => {

    // ── Filtro de disponibles ─────────────────────────────────────────────────
    const filtro       = document.getElementById('filtroDisponibles');
    const bodyDisp     = document.getElementById('bodyDisponibles');
    const sinResult    = document.getElementById('sinResultadosDisponibles');

    if (filtro && bodyDisp) {
        filtro.addEventListener('input', () => {
            const q = filtro.value.trim().toLowerCase();
            let visibles = 0;
            bodyDisp.querySelectorAll('.admin-avail-row').forEach(row => {
                const texto = row.getAttribute('data-busqueda') || '';
                const coincide = texto.includes(q);
                row.style.display = coincide ? '' : 'none';
                if (coincide) visibles++;
            });
            if (sinResult) {
                sinResult.style.display = (visibles === 0 && q !== '') ? 'block' : 'none';
            }
        });
    }

    // ── Flash helpers ─────────────────────────────────────────────────────────
    function showMensaje(texto) {
        const el = document.getElementById('ajaxMensaje');
        if (!el) return;
        el.innerHTML = '<i class="ti ti-circle-check"></i> ' + texto;
        el.style.display = 'flex';
        setTimeout(() => el.style.display = 'none', 3500);
    }

    function showError(texto) {
        const el = document.getElementById('ajaxError');
        if (!el) return;
        el.innerHTML = '<i class="ti ti-alert-circle"></i> ' + texto;
        el.style.display = 'flex';
        setTimeout(() => el.style.display = 'none', 4000);
    }

    // ── Actualizar portada (primera canción de la lista) ──────────────────────
    function actualizarPortada() {
        const primerRow  = document.querySelector('#cancionesWrap .admin-song-row');
        const imgPortada = document.getElementById('portadaPlaylist');
        const iconVacio  = document.getElementById('portadaVacia');

        if (!primerRow) {
            if (imgPortada) { imgPortada.src = ''; imgPortada.style.display = 'none'; }
            if (iconVacio)  iconVacio.style.display = '';
            return;
        }

        const portadaUrl = primerRow.getAttribute('data-portada') || '';
        if (imgPortada) {
            if (portadaUrl) {
                imgPortada.src          = portadaUrl;
                imgPortada.style.display = 'block';
                if (iconVacio) iconVacio.style.display = 'none';
            } else {
                imgPortada.style.display = 'none';
                if (iconVacio) iconVacio.style.display = '';
            }
        }
    }

    // ── Renumerar filas ───────────────────────────────────────────────────────
    function renumerar() {
        document.querySelectorAll('#cancionesWrap .admin-song-row').forEach((row, i) => {
            const num = row.querySelector('.td-num');
            if (num) num.textContent = i + 1;
        });
    }

    // ── Actualizar contador de canciones ──────────────────────────────────────
    function actualizarContador() {
        const countEl = document.getElementById('countCanciones');
        if (!countEl) return;
        const cant = document.querySelectorAll('#cancionesWrap .admin-song-row').length;
        countEl.textContent = cant;
    }

    // ── Construir HTML de una canción en la playlist ──────────────────────────
    function buildSongRow(idCancion, idPlaylist, csrf, titulo, portada, artistas, duracion, num) {
        const coverHTML = portada
            ? `<img src="${portada}" alt=""
                    onerror="this.style.display='none';this.nextElementSibling.style.display='flex'"/>
               <i class="ti ti-music" style="display:none"></i>`
            : `<i class="ti ti-music"></i>`;

        const row = document.createElement('div');
        row.className = 'admin-song-row';
        row.setAttribute('data-id',      idCancion);
        row.setAttribute('data-portada', portada  || '');
        row.setAttribute('data-titulo',  titulo);
        row.setAttribute('data-artistas', artistas);
        row.setAttribute('data-duracion', duracion);
        row.innerHTML = `
            <span class="admin-song-num td-num">${num}</span>
            <div class="admin-song-cover">${coverHTML}</div>
            <div class="admin-song-info">
                <span class="admin-song-title">${titulo}</span>
                <span class="admin-song-artist">${artistas}</span>
            </div>
            <span class="admin-song-dur">${duracion}</span>
            <button type="button" class="admin-song-remove btn-quitar-cancion"
                    title="Quitar de la playlist"
                    data-id="${idCancion}"
                    data-playlist="${idPlaylist}"
                    data-csrf="${csrf}">
                <i class="ti ti-x"></i>
            </button>`;
        return row;
    }

    // ── Construir HTML de una canción disponible ──────────────────────────────
    function buildAvailRow(idCancion, idPlaylist, csrf, titulo, portada, artistas, duracion) {
        const coverHTML = portada
            ? `<img src="${portada}" alt=""
                    onerror="this.style.display='none';this.nextElementSibling.style.display='flex'"/>
               <i class="ti ti-music" style="display:none"></i>`
            : `<i class="ti ti-music"></i>`;

        const row = document.createElement('div');
        row.className = 'admin-avail-row';
        row.setAttribute('data-busqueda', titulo.toLowerCase());
        row.setAttribute('data-id',       idCancion);
        row.setAttribute('data-titulo',   titulo);
        row.setAttribute('data-portada',  portada  || '');
        row.setAttribute('data-duracion', duracion);
        row.setAttribute('data-artistas', artistas);
        row.innerHTML = `
            <div class="admin-avail-cover">${coverHTML}</div>
            <div class="admin-avail-info">
                <span class="admin-avail-title">${titulo}</span>
                <span class="admin-avail-artist">${artistas}</span>
            </div>
            <span class="admin-avail-dur">${duracion}</span>
            <button type="button" class="btn-agregar-avail btn-agregar-cancion"
                    title="Agregar a la playlist"
                    data-id="${idCancion}"
                    data-playlist="${idPlaylist}"
                    data-csrf="${csrf}">
                <i class="ti ti-plus"></i>
            </button>`;
        return row;
    }

    // ── Asegurar que exista el wrapper de canciones ───────────────────────────
    function ensureCancionesWrap() {
        let wrap = document.getElementById('cancionesWrap');
        if (!wrap) {
            // Quitar estado vacío si existe
            const sinCanciones = document.getElementById('sinCanciones');
            if (sinCanciones) sinCanciones.remove();

            wrap = document.createElement('div');
            wrap.id = 'cancionesWrap';
            document.getElementById('listaCanciones').appendChild(wrap);
        }
        return wrap;
    }

    // ── Asegurar que exista el wrapper de disponibles ─────────────────────────
    function ensureBodyDisponibles() {
        let body = document.getElementById('bodyDisponibles');
        if (!body) {
            // Quitar estado "todas agregadas" si existe
            const wrap = document.getElementById('disponiblesWrap');
            if (wrap) wrap.innerHTML = '';
            body = document.createElement('div');
            body.id = 'bodyDisponibles';
            body.className = 'admin-avail-grid';
            if (wrap) wrap.appendChild(body);
        }
        return body;
    }

    // ── AGREGAR canción (AJAX) ────────────────────────────────────────────────
    document.addEventListener('click', function (e) {
        const btn = e.target.closest('.btn-agregar-cancion');
        if (!btn) return;

        const idCancion  = btn.getAttribute('data-id');
        const idPlaylist = btn.getAttribute('data-playlist');
        const csrf       = btn.getAttribute('data-csrf');

        const rowDisp = btn.closest('.admin-avail-row');
        const titulo  = rowDisp.getAttribute('data-titulo')  || '';
        const portada = rowDisp.getAttribute('data-portada') || '';
        const duracion = rowDisp.getAttribute('data-duracion') || '0:00';
        const artistas = rowDisp.getAttribute('data-artistas') || '';

        btn.disabled = true;
        btn.innerHTML = '<i class="ti ti-loader-2"></i>';

        fetch(`/admin/playlists/${idPlaylist}/canciones/agregar-ajax`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
                'X-CSRF-TOKEN': csrf
            },
            body: `idCancion=${idCancion}`
        })
        .then(r => r.json())
        .then(data => {
            if (data.ok) {
                // Quitar de disponibles
                rowDisp.remove();

                // Agregar a canciones de la playlist
                const wrap = ensureCancionesWrap();
                const num  = wrap.querySelectorAll('.admin-song-row').length + 1;
                wrap.appendChild(buildSongRow(idCancion, idPlaylist, csrf, titulo, portada, artistas, duracion, num));

                actualizarPortada();
                actualizarContador();
                showMensaje('Canción agregada correctamente.');
            } else {
                btn.disabled = false;
                btn.innerHTML = '<i class="ti ti-plus"></i>';
                showError(data.error || 'Error al agregar la canción.');
            }
        })
        .catch(() => {
            btn.disabled = false;
            btn.innerHTML = '<i class="ti ti-plus"></i>';
            showError('Error de conexión.');
        });
    });

    // ── QUITAR canción (AJAX) ─────────────────────────────────────────────────
    document.addEventListener('click', function (e) {
        const btn = e.target.closest('.btn-quitar-cancion');
        if (!btn) return;

        const idCancion  = btn.getAttribute('data-id');
        const idPlaylist = btn.getAttribute('data-playlist');
        const csrf       = btn.getAttribute('data-csrf');

        btn.disabled = true;
        btn.innerHTML = '<i class="ti ti-loader-2"></i>';

        fetch(`/admin/playlists/${idPlaylist}/canciones/eliminar-ajax/${idCancion}`, {
            method: 'POST',
            headers: { 'X-CSRF-TOKEN': csrf }
        })
        .then(r => r.json())
        .then(data => {
            if (data.ok) {
                const row     = btn.closest('.admin-song-row');
                const titulo  = row.querySelector('.admin-song-title')?.textContent || '';
                const portada = row.getAttribute('data-portada') || '';
                const artistas = row.getAttribute('data-artistas') || '';
                const duracion = row.querySelector('.admin-song-dur')?.textContent.trim() || '0:00';

                row.remove();
                renumerar();
                actualizarPortada();
                actualizarContador();

                // Devolver a disponibles
                const bodyD = ensureBodyDisponibles();
                bodyD.appendChild(buildAvailRow(idCancion, idPlaylist, csrf, titulo, portada, artistas, duracion));

                // Si no quedan canciones, mostrar estado vacío
                const wrap = document.getElementById('cancionesWrap');
                if (wrap && wrap.querySelectorAll('.admin-song-row').length === 0) {
                    wrap.remove();
                    const lista = document.getElementById('listaCanciones');
                    const sinCanciones = document.createElement('div');
                    sinCanciones.id = 'sinCanciones';
                    sinCanciones.className = 'empty-state';
                    sinCanciones.style.padding = '20px 0 16px';
                    sinCanciones.innerHTML = `
                        <div class="empty-state-icon"><i class="ti ti-music-off"></i></div>
                        <p>Esta playlist no tiene canciones aún.</p>`;
                    lista.appendChild(sinCanciones);
                }

                showMensaje('Canción quitada de la playlist.');
            } else {
                btn.disabled = false;
                btn.innerHTML = '<i class="ti ti-x"></i>';
                showError(data.error || 'Error al quitar la canción.');
            }
        })
        .catch(() => {
            btn.disabled = false;
            btn.innerHTML = '<i class="ti ti-x"></i>';
            showError('Error de conexión.');
        });
    });

    // Ejecutar al cargar
    actualizarPortada();
    actualizarContador();
});