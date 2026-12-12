// i dont know what im doing

window.onload = onBodyLoad;

function onBodyLoad() {
    writePlayerNames();
}

function writePlayerNames() {
    let list = document.getElementById("playerlist");

    fetch("/api/player-names")
        .then(r => r.json())
        .then(d => {

            for (let name of d.data) {
                let element = document.createElement("li");
                element.innerText = name;
                list.appendChild(element);
            }
        });
}