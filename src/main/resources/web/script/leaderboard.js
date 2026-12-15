window.onload = onBodyLoad;


function onBodyLoad() {
    let table = document.getElementById("playerList")

    fetch("/api/game/duel/stats")
        .then(d => d.json())
        .then(d => {
            if (d.success) {

                for (let stats of d.stats) {
                    let row = document.createElement("tr")

                    let playerName = document.createElement("td")
                    playerName.append(playerElementWithFace(stats.uuid, 16))
                    row.append(playerName)

                    let kills = document.createElement("td")
                    kills.innerText = stats.kills
                    row.append(kills)

                    let deaths = document.createElement("td")
                    deaths.innerText = stats.deaths
                    row.append(deaths)

                    let totemPops = document.createElement("td")
                    totemPops.innerText = stats.totem_pops
                    row.append(totemPops)

                    let wins = document.createElement("td")
                    wins.innerText = stats.wins
                    row.append(wins)

                    let gamesPlayed = document.createElement("td")
                    gamesPlayed.innerText = stats.games_played
                    row.append(gamesPlayed)


                    table.append(row)
                }

            }
        })
}