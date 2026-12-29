
const IS_VITE_DEV =  import.meta.env.DEV
const DEV_SERVER_URL = "http://localhost:8080"

const modEndpoint = (uri) => IS_VITE_DEV ? DEV_SERVER_URL + uri : uri


export function fetchTappaaApi(uri) {
    return fetch(uri)
    .then(d => {
        if (d.ok) {
            return d.json()
        } else throw new Error(`tappaa api got mad (response code: ${d.status} ${d.statusText})`)
    })
    .then(d => {
        if (d.success) {
            return d
        } else throw new Error(`tappaa returned error (${d.err})`)
    })
}

export const tappaaSseEndpoint = () => modEndpoint("/sse")
export const endpoint_DuelStatsArr = () => modEndpoint("/api/tappaa/stats/game")


export function onlinePlayerUuids() {
    return fetchTappaaApi(modEndpoint("/api/tappaa/players/online?property=UUID"))
    .then(d => d.players)
}