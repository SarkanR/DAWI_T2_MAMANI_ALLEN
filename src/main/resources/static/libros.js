const apiLibros = "/api/libros";
const formulario = document.querySelector("#registro");
const botonRegistrar = document.querySelector("#registrar");
const mensaje = document.querySelector("#mensaje");
const filtro = document.querySelector("#filtro");
const filas = document.querySelector("#filas");
const estado = document.querySelector("#estado");

let libros = [];

function normalizar(texto) {
    return texto.trim().toLowerCase().normalize("NFD").replace(/\p{M}/gu, "");
}

function mostrarListado() {
    const consulta = normalizar(filtro.value);
    const resultado = libros.filter(libro =>
        normalizar(`${libro.titulo} ${libro.autor} ${libro.isbn}`).includes(consulta)
    );

    filas.replaceChildren();
    for (const libro of resultado) {
        const fila = filas.insertRow();
        for (const valor of [libro.id, libro.titulo, libro.autor, libro.isbn, libro.stock]) {
            fila.insertCell().textContent = valor;
        }
    }

    if (resultado.length) {
        estado.textContent = `Mostrando ${resultado.length} de ${libros.length} libros.`;
    } else {
        estado.textContent = consulta ? "No hay coincidencias." : "Aún no hay libros registrados.";
    }
}

async function cargarLibros() {
    try {
        const respuesta = await fetch(apiLibros, { cache: "no-store" });
        if (!respuesta.ok) {
            throw new Error();
        }
        libros = await respuesta.json();
        filtro.disabled = false;
        mostrarListado();
    } catch {
        libros = [];
        filas.replaceChildren();
        filtro.disabled = true;
        estado.textContent = "No se pudo cargar el catálogo.";
    }
}

function mostrarMensaje(texto, esError) {
    mensaje.textContent = texto;
    mensaje.classList.toggle("error", esError);
    mensaje.hidden = false;
}

formulario.addEventListener("submit", async evento => {
    evento.preventDefault();

    const datos = new FormData(formulario);
    const stock = datos.get("stock");
    const libro = {
        titulo: datos.get("titulo").trim(),
        autor: datos.get("autor").trim(),
        isbn: datos.get("isbn").trim(),
        stock: stock === "" ? null : Number(stock)
    };

    botonRegistrar.disabled = true;
    mensaje.hidden = true;

    try {
        const respuesta = await fetch(apiLibros, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(libro)
        });

        const resultado = await respuesta.json();
        if (!respuesta.ok) {
            mostrarMensaje(resultado.message || "No se pudo registrar el libro.", true);
            return;
        }

        formulario.reset();
        filtro.value = "";
        mostrarMensaje(`Libro registrado correctamente. ID ${resultado.id}.`, false);
        await cargarLibros();
    } catch {
        mostrarMensaje("No se pudo completar el registro.", true);
    } finally {
        botonRegistrar.disabled = false;
    }
});

filtro.addEventListener("input", mostrarListado);
await cargarLibros();
