'use strict';

// ── Variables globales ────────────────────────────────────────
let cancionesSeleccionadas = [];
let playlistSeleccionadaId = null;
let botonPreviewActivo = null;
let timeoutBusqueda = null;

// ── Referencias al DOM ────────────────────────────────────────
const inputBuscar      = document.getElementById('inputBuscarCancion');
const resultadosDiv    = document.getElementById('resultadosBusqueda');
const seleccionadasDiv = document.getElementById('cancionesSeleccionadas');
const estadoVacio      = document.getElementById('estadoVacioSeleccion');
const form             = document.getElementById('formPlaylist');
const btnLimpiar       = document.getElementById('btnLimpiar');
const alertaContenedor = document.getElementById('alertaContenedor');
const audio            = document.getElementById('reproductorPreview');

// ── Helpers ───────────────────────────────────────────────────
function escapeHtml(texto) {
    const div = document.createElement('div');
    div.textContent = texto || '';
    return div.innerHTML;
}

function mostrarAlerta(mensaje, tipo) {
    const clase = tipo === 'success' ? 'success-msg' : 'error-msg';
    const icono = tipo === 'success' ? 'ti-circle-check' : 'ti-alert-circle';
    alertaContenedor.innerHTML =
        '<div class="' + clase + '"><i class="ti ' + icono + '"></i> ' + mensaje + '</div>';
    setTimeout(function () { alertaContenedor.innerHTML = ''; }, 4000);
}

// ── Búsqueda con debounce ─────────────────────────────────────
inputBuscar.addEventListener('input', function () {
    const texto = inputBuscar.value.trim();
    clearTimeout(timeoutBusqueda);
    if (texto.length < 2) { resultadosDiv.innerHTML = ''; return; }
    timeoutBusqueda = setTimeout(function () { buscarCanciones(texto); }, 400);
});

function buscarCanciones(texto) {
    resultadosDiv.innerHTML = '<p class="form-hint">Buscando...</p>';
    fetch(urlBuscar + '?q=' + encodeURIComponent(texto))
        .then(function (resp) {
            if (!resp.ok) throw new Error('Error en la búsqueda');
            return resp.json();
        })
        .then(function (data) { renderResultados(data); })
        .catch(function () {
            resultadosDiv.innerHTML = '<p class="form-hint">No se pudo buscar en este momento. Intenta de nuevo.</p>';
        });
}

function renderResultados(canciones) {
    resultadosDiv.innerHTML = '';
    if (!canciones || canciones.length === 0) {
        resultadosDiv.innerHTML = '<p class="form-hint">No se encontraron resultados.</p>';
        return;
    }

    canciones.forEach(function (c) {
        const yaAgregada = cancionesSeleccionadas.some(function (s) { return s.deezerId === c.id; });
        const cover   = (c.album && c.album.cover_small) ? c.album.cover_small : '';
        const artista = c.artist ? c.artist.name : 'Desconocido';

        const fila = document.createElement('div');
        fila.className = 'resultado-cancion';
        fila.innerHTML =
            '<img class="resultado-cover" src="' + cover + '" alt="">' +
            '<div class="resultado-info">' +
                '<div class="resultado-titulo">'  + escapeHtml(c.title)   + '</div>' +
                '<div class="resultado-artista">' + escapeHtml(artista)   + '</div>' +
            '</div>' +
            '<div class="resultado-acciones">' +
                '<button type="button" class="btn-preview" data-preview="' + (c.preview || '') + '" title="Escuchar preview">' +
                    '<i class="ti ti-player-play"></i>' +
                '</button>' +
                '<button type="button" class="btn-action ' + (yaAgregada ? 'btn-delete' : 'btn-edit') + ' btn-agregar">' +
                    '<i class="ti ti-' + (yaAgregada ? 'check' : 'plus') + '"></i> ' +
                    (yaAgregada ? 'Agregada' : 'Agregar') +
                '</button>' +
            '</div>';

        fila.querySelector('.btn-preview').addEventListener('click', function () {
            togglePreview(fila.querySelector('.btn-preview'));
        });

        const btnAgregar = fila.querySelector('.btn-agregar');
        if (!yaAgregada) {
            btnAgregar.addEventListener('click', function () {
                agregarCancion(c);
                renderResultados(canciones);   // refresca los botones del buscador
            });
        }

        resultadosDiv.appendChild(fila);
    });
}

// ── Preview de audio ──────────────────────────────────────────
function togglePreview(boton) {
    const url = boton.getAttribute('data-preview');
    if (!url) { mostrarAlerta('Esta canción no tiene preview disponible.', 'error'); return; }

    if (botonPreviewActivo === boton && !audio.paused) {
        audio.pause();
        boton.classList.remove('is-playing');
        boton.innerHTML = '<i class="ti ti-player-play"></i>';
        botonPreviewActivo = null;
        return;
    }

    if (botonPreviewActivo) {
        botonPreviewActivo.classList.remove('is-playing');
        botonPreviewActivo.innerHTML = '<i class="ti ti-player-play"></i>';
    }

    audio.src = url;
    audio.play();
    boton.classList.add('is-playing');
    boton.innerHTML = '<i class="ti ti-player-pause"></i>';
    botonPreviewActivo = boton;
}

audio.addEventListener('ended', function () {
    if (botonPreviewActivo) {
        botonPreviewActivo.classList.remove('is-playing');
        botonPreviewActivo.innerHTML = '<i class="ti ti-player-play"></i>';
        botonPreviewActivo = null;
    }
});

// ── Selección de canciones ────────────────────────────────────
function agregarCancion(c) {
    cancionesSeleccionadas.push({
        deezerId:   c.id,
        titulo:     c.title,
        duracion:   c.duration || 0,
        previewUrl: c.preview || '',
        portadaUrl: (c.album && c.album.cover_small) ? c.album.cover_small : '',
        artista:    c.artist ? c.artist.name : 'Desconocido'
    });
    renderSeleccionadas();
}

function quitarCancion(deezerId) {
    cancionesSeleccionadas = cancionesSeleccionadas.filter(function (s) { return s.deezerId !== deezerId; });
    renderSeleccionadas();
}

function renderSeleccionadas() {
    seleccionadasDiv.innerHTML = '';
    if (cancionesSeleccionadas.length === 0) {
        seleccionadasDiv.appendChild(estadoVacio);
        return;
    }
    cancionesSeleccionadas.forEach(function (s, index) {
        const chip = document.createElement('div');
        chip.className = 'cancion-chip';
        chip.innerHTML =
            '<div class="cancion-chip-pos">' + (index + 1) + '</div>' +
            '<img class="cancion-chip-cover" src="' + s.portadaUrl + '" alt="">' +
            '<div class="cancion-chip-info">' +
                '<div class="cancion-chip-titulo">'  + escapeHtml(s.titulo)  + '</div>' +
                '<div class="cancion-chip-artista">' + escapeHtml(s.artista) + '</div>' +
            '</div>' +
            '<button type="button" class="btn-quitar-cancion" title="Quitar"><i class="ti ti-x"></i></button>';

        chip.querySelector('.btn-quitar-cancion').addEventListener('click', function () {
            quitarCancion(s.deezerId);
        });
        seleccionadasDiv.appendChild(chip);
    });
}

// ── Crear playlist (formulario principal) ─────────────────────
form.addEventListener('submit', function (e) {
    e.preventDefault();
    const nombre = document.getElementById('nombrePlaylist').value.trim();
    if (nombre.length < 2) {
        mostrarAlerta('El nombre de la playlist debe tener al menos 2 caracteres.', 'error');
        return;
    }

    const payload = {
        nombre: nombre,
        canciones: cancionesSeleccionadas.map(function (s) {
            return { deezerId: s.deezerId, titulo: s.titulo, duracion: s.duracion,
                     previewUrl: s.previewUrl, portadaUrl: s.portadaUrl };
        })
    };

    const btnSubmit = form.querySelector('button[type="submit"]');
    btnSubmit.disabled = true;

    const csrfToken  = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

    fetch(urlCrear, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', [csrfHeader]: csrfToken },
        body: JSON.stringify(payload)
    })
    .then(function (resp) {
        if (!resp.ok) throw new Error('No se pudo guardar');
        return resp.json();
    })
    .then(function () {
        mostrarAlerta('Playlist guardada correctamente.', 'success');
        limpiarFormulario();
        cargarMisPlaylists();   // refresca el listado automáticamente
    })
    .catch(function () {
        mostrarAlerta('Ocurrió un error al guardar la playlist. Intenta de nuevo.', 'error');
    })
    .finally(function () { btnSubmit.disabled = false; });
});

btnLimpiar.addEventListener('click', limpiarFormulario);

function limpiarFormulario() {
    document.getElementById('nombrePlaylist').value = '';
    inputBuscar.value = '';
    resultadosDiv.innerHTML = '';
    cancionesSeleccionadas = [];
    renderSeleccionadas();
}

// ── Listado de mis playlists ──────────────────────────────────
async function cargarMisPlaylists() {
    const contenedor = document.getElementById('misPlaylists');
    if (!contenedor) return;

    contenedor.innerHTML = '<p class="form-hint">Cargando...</p>';

    try {
        const resp = await fetch(urlMisPlaylists);
        const playlists = await resp.json();

        if (playlists.length === 0) {
            contenedor.innerHTML =
                '<div style="padding:32px 0; text-align:center;">' +
                    '<i class="ti ti-playlist-off" style="font-size:32px; color:var(--dim);"></i>' +
                    '<p style="color:var(--dim); margin-top:8px;">Aún no tienes playlists</p>' +
                '</div>';
            return;
        }

        contenedor.innerHTML = playlists.map(function (p) {
            return '<div class="resultado-cancion" style="cursor:pointer; justify-content: space-between;">' +
                        '<div style="display:flex; align-items:center; gap:14px; flex:1; min-width:0;" onclick="abrirPlaylist(' + p.idPlaylist + ', \'' + escapeHtml(p.nombre) + '\')">' +
                            '<div style="width:44px;height:44px;border-radius:6px;background:var(--card);' +
                                        'display:flex;align-items:center;justify-content:center;flex-shrink:0;">' +
                                '<i class="ti ti-playlist" style="font-size:20px;color:var(--green);"></i>' +
                            '</div>' +
                            '<div class="resultado-info">' +
                                '<div class="resultado-titulo">' + escapeHtml(p.nombre) + '</div>' +
                                '<div class="resultado-artista">Creada el ' + p.fechaCreacion + '</div>' +
                            '</div>' +
                        '</div>' +
                        // 🔥 Botón eliminar
                        '<button class="btn-action btn-delete" style="flex-shrink:0;" ' +
                                'onclick="eliminarPlaylist(' + p.idPlaylist + ', \'' + escapeHtml(p.nombre) + '\'); event.stopPropagation();">' +
                            '<i class="ti ti-trash"></i> Eliminar' +
                        '</button>' +
                    '</div>';
        }).join('');

    } catch (e) {
        contenedor.innerHTML = '<p class="form-hint">No se pudieron cargar las playlists.</p>';
        console.error('Error cargando playlists:', e);
    }
}

// ── Detalle de una playlist ───────────────────────────────────
async function abrirPlaylist(idPlaylist, nombre) {
    playlistSeleccionadaId = idPlaylist;
    document.getElementById('nombrePlaylistDetalle').textContent = nombre;

    const lista = document.getElementById('listaCancionesDetalle');
    lista.innerHTML = '<p class="form-hint">Cargando...</p>';

    const seccion = document.getElementById('seccionDetalle');
    seccion.style.display = 'block';
    seccion.scrollIntoView({ behavior: 'smooth' });

    try {
        const resp     = await fetch(urlCancionesPlaylist.replace('__ID__', idPlaylist));
        const canciones = await resp.json();

        if (canciones.length === 0) {
            lista.innerHTML = '<p class="form-hint">Esta playlist no tiene canciones aún.</p>';
            return;
        }

        lista.innerHTML = canciones.map(function (c) {
            return '<div class="cancion-chip">' +
                '<span class="cancion-chip-pos">' + c.posicion + '</span>' +
                '<img class="cancion-chip-cover" src="' + (c.portadaUrl || '') + '" ' +
                     'onerror="this.style.display=\'none\'" alt="">' +
                '<div class="cancion-chip-info">' +
                    '<div class="cancion-chip-titulo">'  + escapeHtml(c.titulo) + '</div>' +
                    '<div class="cancion-chip-artista">' + c.duracion           + '</div>' +
                '</div>' +
            '</div>';
        }).join('');

    } catch (e) {
        lista.innerHTML = '<p style="color:#ff6b7a;">Error al cargar canciones.</p>';
    }
}

// ── Agregar canciones a playlist existente ────────────────────
const formAgregar = document.getElementById('formAgregarCanciones');
if (formAgregar) {
    formAgregar.addEventListener('submit', async function (e) {
        e.preventDefault();

        if (!playlistSeleccionadaId) {
            mostrarAlerta('Selecciona una playlist primero.', 'error');
            return;
        }
        if (cancionesSeleccionadas.length === 0) {
            mostrarAlerta('Busca y selecciona al menos una canción.', 'error');
            return;
        }

        const csrfToken  = document.querySelector('meta[name="_csrf"]').getAttribute('content');
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

        const payload = cancionesSeleccionadas.map(function (s) {
            return { deezerId: s.deezerId, titulo: s.titulo, duracion: s.duracion,
                     previewUrl: s.previewUrl, portadaUrl: s.portadaUrl };
        });

        try {
            const resp = await fetch(
                urlAgregarCanciones.replace('__ID__', playlistSeleccionadaId),
                { method: 'POST',
                  headers: { 'Content-Type': 'application/json', [csrfHeader]: csrfToken },
                  body: JSON.stringify(payload) }
            );

            if (resp.ok) {
                mostrarAlerta('Canciones agregadas correctamente.', 'success');
                cancionesSeleccionadas = [];
                renderSeleccionadas();
                // refresca el detalle para ver las canciones nuevas
                abrirPlaylist(
                    playlistSeleccionadaId,
                    document.getElementById('nombrePlaylistDetalle').textContent
                );
            } else {
                mostrarAlerta('Error al agregar canciones.', 'error');
            }
        } catch (err) {
            mostrarAlerta('Error de conexión.', 'error');
        }
    });
}

// ── Eliminar playlist ──────────────────────────────────────────
async function eliminarPlaylist(idPlaylist, nombre) {
    if (!confirm('¿Seguro que quieres eliminar la playlist "' + nombre + '"? Esta acción no se puede deshacer.')) {
        return;
    }

    try {
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content') || '';
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content') || 'X-CSRF-TOKEN';

        const response = await fetch('/cliente/playlists/' + idPlaylist, {
            method: 'DELETE',
            headers: {
                [csrfHeader]: csrfToken
            }
        });

        if (response.ok) {
            mostrarAlerta('✅ Playlist "' + nombre + '" eliminada correctamente.', 'success');
            
            // Si la playlist eliminada es la que está abierta en detalle, cerrarla
            if (playlistSeleccionadaId === idPlaylist) {
                const seccion = document.getElementById('seccionDetalle');
                if (seccion) seccion.style.display = 'none';
                playlistSeleccionadaId = null;
            }
            
            // Recargar la lista de playlists
            cargarMisPlaylists();
        } else {
            const error = await response.text();
            mostrarAlerta('❌ Error al eliminar: ' + error, 'error');
        }
    } catch (err) {
        console.error('Error eliminando playlist:', err);
        mostrarAlerta('❌ Error de conexión.', 'error');
    }
}

// ── Inicialización ────────────────────────────────────────────
renderSeleccionadas();
cargarMisPlaylists();