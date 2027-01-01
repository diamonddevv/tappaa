
const IS_VITE_DEV: boolean = import.meta.env.DEV
const DEV_SERVER_URL: string = "http://localhost:8080"

function modEndpoint(uri: string): string {
    return IS_VITE_DEV ? DEV_SERVER_URL + uri : uri
}


export function fetchTappaaApi(uri) {
    return fetch(uri)
    .then(d => {
        if (d.ok) {
            return d.json()
        } else throw new Error(`tappaa api fuckup (response code: ${d.status} ${d.statusText})`)
    })
    .then(d => {
        if (d.success) {
            return d
        } else throw new Error(`tappaa returned error (${d.err})`)
    })
}

export const tappaaSseEndpoint = () => modEndpoint("/sse")
export const endpoint_DuelStatsArr = () => modEndpoint("/api/tappaa/stats/game")


export function onlinePlayerUuids(): Promise<Uuid[]> {
    return fetchTappaaApi(modEndpoint("/api/tappaa/players/online?property=UUID"))
    .then(d => d.players)
}

export async function playerInfo(uuid: Uuid): Promise<{
    name: string,
    group: Uuid,
    game: Uuid,
    team: Identifier,
}> {
    return fetchTappaaApi(modEndpoint(`/api/tappaa/info/player?uuid=${uuid}`))
}

export async function groupTeamInfo(id: Identifier): Promise<any> { // todo: make this return some TS representation of the object
    return fetchTappaaApi(modEndpoint(`/api/tappaa/info/team?id=${id}`)).then(d => d.team)
}

export async function rawTeamNameFromId(id: Identifier): Promise<string> {
    return groupTeamInfo(id).then(team => team.title.fallback) // todo: resolve this better in the same way minecraft does (either literal text or translation key?)
}
