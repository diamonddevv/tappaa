window.onload = onBodyLoad;


function onBodyLoad() {
    let table = document.getElementById("playerList")

    fetch("/api/server/players?property=UUID")
        .then(d => d.json())
        .then(d => {
            if (d.success) {

                for (let uuid of d.players) {
                    let row = document.createElement("tr")

                    let playerName = document.createElement("td")
                    playerName.append(playerElementWithFace(uuid, 16))

                    row.append(playerName)
                    table.append(row)
                }

            }
        })
}