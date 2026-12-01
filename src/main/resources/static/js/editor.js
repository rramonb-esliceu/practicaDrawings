const canvas = document.getElementById("canvas");

const ampladaInput = document.getElementById("amplada");
const alcadaInput = document.getElementById("alcada");

const objectesList = document.getElementById("objectes");
const btnBorraTot = document.getElementById("btnBorraTot");

const colorInput = document.getElementById("color");
const tamanyInput = document.getElementById("tamany");
const einesSelect = document.getElementById("eines");

const nomDibuixInput = document.getElementById("nomDibuix");
const btnDesa = document.getElementById("btnDesa");
const formGuardar = document.getElementById("formGuardar");

const inputOcultNom = document.getElementById("inputOcultNom");
const inputOcultAmplada = document.getElementById("inputOcultAmplada");
const inputOcultAlcada = document.getElementById("inputOcultAlcada");
const inputOcultFormes = document.getElementById("inputOcultFormes");

const btnDesfer = document.getElementById("btnDesfer");
const btnRefer = document.getElementById("btnRefer");

let historialDesfer = [];
let historialRefer = [];

function guardarEstat() {
    historialDesfer.push(JSON.stringify(figures));
    historialRefer = [];
}

const ctx = canvas.getContext("2d");

let figures = [];
let comptadorFigures = 0;

if (formesGuardades != null) {
    for (let i = 0; i < formesGuardades.length; i++) {
        let figura = JSON.parse(formesGuardades[i]);
        figures.push(figura);
        if (figura.nom) {
            let parts = figura.nom.split(" ");
            let num = Number(parts[parts.length - 1]);
            if (num > comptadorFigures) {
                comptadorFigures = num;
            }
        }
    }
    pintarFigura();
    actualitzarLlistaObjectes();
}

ampladaInput.addEventListener("input", function () {
    if (ampladaInput.value > 800) {
        ampladaInput.value = 800;
    }

    if (ampladaInput.value > 0) {
        canvas.width = ampladaInput.value;
        pintarFigura();
    }

});

alcadaInput.addEventListener("input", function () {
    if (alcadaInput.value > 600) {
        alcadaInput.value = 600;
    }

    if (alcadaInput.value > 0) {
        canvas.height = alcadaInput.value;
        pintarFigura();
    }
});

canvas.addEventListener('click', function (event) {
    if (!esPropietari) return;
    if (einesSelect.value === "5" || einesSelect.value === "7") {
        return;
    }
    const canvasTamany = canvas.getBoundingClientRect();
    const x = event.clientX - canvasTamany.left;
    const y = event.clientY - canvasTamany.top;

    if (einesSelect.value === "6") {
        if (!liniaEnCurs) {
            liniaEnCurs = true;
            comptadorFigures++;
            guardarEstat();
            let novaFigura = {
                forma: "6",
                color: colorInput.value,
                tamany: Number(tamanyInput.value),
                punts: [{ x: x, y: y }],
                nom: einesSelect.options[einesSelect.selectedIndex].text + " " + (comptadorFigures)
            }
            figures.push(novaFigura);
            actualitzarLlistaObjectes();
            pintarFigura();
        } else {
            let liniaActual = figures[figures.length - 1];
            liniaActual.punts.push({ x: x, y: y });
            pintarFigura();
        }
        return;
    }
    guardarEstat();
    comptadorFigures++;
    let novaFigura = {
        forma: einesSelect.value,
        posicionX: x,
        posicionY: y,
        color: colorInput.value,
        tamany: tamanyInput.value,
        nom: einesSelect.options[einesSelect.selectedIndex].text + " " + (comptadorFigures)
    };
    figures.push(novaFigura);
    pintarFigura();
    actualitzarLlistaObjectes();
});

let dibuixant = false;
let liniaEnCurs = false;

canvas.addEventListener('dblclick', function (event) {
    liniaEnCurs = false;
    figuraSeleccionada = null; 
    redimensionant = false;
});

if (einesSelect !== null) { einesSelect.addEventListener('change', function () { 
    liniaEnCurs = false;
    figuraSeleccionada = null; 
    redimensionant = false;
 }); }

canvas.addEventListener('mousedown', function (event) {
    if (!esPropietari) return;
    if (einesSelect.value === "5") {
        dibuixant = true;

        const canvasTamany = canvas.getBoundingClientRect();
        const x = event.clientX - canvasTamany.left;
        const y = event.clientY - canvasTamany.top;

        guardarEstat();
        comptadorFigures++;
        let novaFigura = {
            forma: "5",
            color: colorInput.value,
            tamany: Number(tamanyInput.value),
            punts: [{ x: x, y: y }],
            nom: einesSelect.options[einesSelect.selectedIndex].text + " " + (comptadorFigures)
        };

        figures.push(novaFigura);
        pintarFigura();
        actualitzarLlistaObjectes();
    } else if (einesSelect.value === "7") {
        const canvasTamany = canvas.getBoundingClientRect();
        const x = event.clientX - canvasTamany.left;
        const y = event.clientY - canvasTamany.top;

        figuraSeleccionada = trobarFigura(x, y);
        redimensionant = false;

        if (figuraSeleccionada !== null) {
            guardarEstat();
            arrossegant = true;
            ultimX = x;
            ultimY = y;
        }
        pintarFigura();
    }
});

canvas.addEventListener('mousemove', function (event) {
    const canvasTamany = canvas.getBoundingClientRect();
    const x = event.clientX - canvasTamany.left;
    const y = event.clientY - canvasTamany.top;

    if (dibuixant) {
        let trazo = figures[figures.length - 1];
        trazo.punts.push({ x: x, y: y });
        pintarFigura();
    } else if (arrossegant && figuraSeleccionada !== null) {
        let dx = x - ultimX;
        let dy = y - ultimY;
        ultimX = x;
        ultimY = y;

        if (figuraSeleccionada.forma === "5" || figuraSeleccionada.forma === "6") {
            for (let p of figuraSeleccionada.punts) {
                p.x += dx;
                p.y += dy;
            }
        } else {
            figuraSeleccionada.posicionX += dx;
            figuraSeleccionada.posicionY += dy;
        }
        pintarFigura();
    }
});

canvas.addEventListener('mouseup', function () {
    dibuixant = false;
    arrossegant = false;
});
if (btnDesa !== null) {
    btnDesa.addEventListener("click", function () {
        let nomFinal = nomDibuixInput.value.trim();
        if (nomFinal === "") {
            nomFinal = "Dibuix_" + new Date().toISOString().replace(/[:.]/g, "-");
        }

        let formesJSON = "";
        for (let i = 0; i < figures.length; i++) {
            let figuraString = JSON.stringify(figures[i]);
            if (i === 0) {
                formesJSON += figuraString;
            } else {
                formesJSON += "###" + figuraString;
            }
        }
        inputOcultNom.value = nomFinal;
        inputOcultAmplada.value = canvas.width;
        inputOcultAlcada.value = canvas.height;
        inputOcultFormes.value = formesJSON;

        formGuardar.submit();
    });
}

function pintarFigura() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    for (let f of figures) {
        ctx.fillStyle = f.color;
        ctx.strokeStyle = f.color;
        switch (f.forma) {
            case "1":
                ctx.beginPath();
                ctx.arc(f.posicionX, f.posicionY, f.tamany, 0, 2 * Math.PI);
                ctx.fill();
                break;
            case "2":
                ctx.fillRect(f.posicionX - f.tamany / 2, f.posicionY - f.tamany / 2, f.tamany, f.tamany);
                break;
            case "3":
                const h = f.tamany * (Math.sqrt(3) / 2);
                ctx.beginPath();
                ctx.moveTo(f.posicionX, f.posicionY - (2 / 3) * h);
                ctx.lineTo(f.posicionX + f.tamany / 2, f.posicionY + (1 / 3) * h);
                ctx.lineTo(f.posicionX - f.tamany / 2, f.posicionY + (1 / 3) * h);
                ctx.closePath();
                ctx.fill();
                break;
            case "4":
                ctx.beginPath();
                for (let i = 0; i < 14; i++) {
                    let radi;

                    if (i % 2 === 0) {
                        radi = f.tamany;
                    } else {
                        radi = f.tamany / 2;
                    }
                    let graus = 90 + i * (360 / 14);
                    let angle = graus * Math.PI / 180;

                    let vx = f.posicionX + radi * Math.cos(angle);
                    let vy = f.posicionY - radi * Math.sin(angle);

                    if (i === 0) {
                        ctx.moveTo(vx, vy);
                    } else {
                        ctx.lineTo(vx, vy);
                    }
                }
                ctx.closePath()
                ctx.fill();
                break;
            case "5":
            case "6":
                if (f.punts.length > 0) {
                    ctx.beginPath();
                    ctx.lineWidth = f.tamany;
                    ctx.lineCap = "round";
                    ctx.lineJoin = "round";
                    ctx.moveTo(f.punts[0].x, f.punts[0].y);
                    for (let i = 1; i < f.punts.length; i++) {
                        ctx.lineTo(f.punts[i].x, f.punts[i].y);
                    }
                    ctx.stroke();
                }
                break;
        }
    }
}

function actualitzarLlistaObjectes() {
    objectesList.innerHTML = "";
    for (let i = 0; i < figures.length; i++) {
        const li = document.createElement("li");
        li.textContent = figures[i].nom || "Objecte " + (i + 1);
        if (esPropietari) {
            const btnBorrar = document.createElement("button");
            btnBorrar.type = "button";
            btnBorrar.textContent = "Borrar";
            btnBorrar.addEventListener("click", function () {
                guardarEstat();
                liniaEnCurs = false;
                figuraSeleccionada = null; 
                redimensionant = false;
                figures.splice(i, 1);
                pintarFigura();
                actualitzarLlistaObjectes();
            });
            li.appendChild(btnBorrar);
        }
        objectesList.appendChild(li);
    }
}

if (btnBorraTot !== null && esPropietari) {
    btnBorraTot.addEventListener("click", function () {
        if (figures.length > 0) {
            guardarEstat();
        }
        liniaEnCurs = false;
        figuraSeleccionada = null;
        redimensionant = false;
        comptadorFigures = 0;
        figures = [];
        pintarFigura();
        actualitzarLlistaObjectes();
    });
}

if (btnDesfer !== null) {
    btnDesfer.addEventListener("click", function () {
        if (historialDesfer.length === 0) return;
        liniaEnCurs = false;
        figuraSeleccionada = null; 
        redimensionant = false;
        historialRefer.push(JSON.stringify(figures));
        figures = JSON.parse(historialDesfer.pop());
        pintarFigura();
        actualitzarLlistaObjectes();
    });
}

if (btnRefer !== null) {
    btnRefer.addEventListener("click", function () {
        if (historialRefer.length === 0) return;
        liniaEnCurs = false;
        figuraSeleccionada = null; 
        redimensionant = false;
        historialDesfer.push(JSON.stringify(figures));
        figures = JSON.parse(historialRefer.pop());
        pintarFigura();
        actualitzarLlistaObjectes();
    });
}

let figuraSeleccionada = null;
let arrossegant = false;
let redimensionant = false;
let ultimX = 0;
let ultimY = 0;
function trobarFigura(x, y) {
    for (let i = figures.length - 1; i >= 0; i--) {
        let f = figures[i];
        if (f.forma === "5" || f.forma === "6") {
            for (let p of f.punts) {
                if (Math.hypot(x - p.x, y - p.y) <= Math.max(Number(f.tamany), 10)) {
                    return f;
                }
            }
        } else {
            let radi = (f.forma === "2" || f.forma === "3") ? Number(f.tamany) / 2 : Number(f.tamany);
            if (Math.hypot(x - f.posicionX, y - f.posicionY) <= Math.max(radi, 15)) {
                return f;
            }
        }
    }
    return null;
}

canvas.addEventListener("wheel", function (event) {
    if (!esPropietari || figuraSeleccionada === null) return;
    event.preventDefault(); // Evita que la página entera haga scroll

    if (!redimensionant) {
        guardarEstat();
        redimensionant = true;
    }

    let canvi = event.deltaY < 0 ? 5 : -5; // Rueda arriba agranda, abajo encoge
    let nouTamany = Number(figuraSeleccionada.tamany) + canvi;
    if (nouTamany < 5) nouTamany = 5;

    figuraSeleccionada.tamany = nouTamany;
    pintarFigura();
});