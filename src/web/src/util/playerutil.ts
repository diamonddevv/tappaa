
const CACHE_TTL: number = 24 * 60 * 60 * 1000 // 24h


class CachedPlayerProfile {
    time: number
    data: any
}

class CachedPlayerMug {
    time: number
    data: string
}

export async function getOrCachePlayerProfile(uuid: Uuid): Promise<any> {
    let id: string = uuid.replaceAll("-", "")
    let key: string = `profile:${id}`

    try {
        let cached: CachedPlayerProfile = JSON.parse(localStorage.getItem(key))
        if (cached) {
            if (cached.time + CACHE_TTL >= Date.now()) {
                return cached.data;
            } else {
                localStorage.removeItem(key)
            }
        }
    } catch {}


    return fetch(`https://mineskin.eu/profile/${id}.json`)
        .catch(reason => {})
        .then(response => {
            if (!response) return;
            
            if (!response.ok) throw new Error(`couldnt fetch profile of user with key ${key} (status: ${response.status} ${response.statusText}`)
            return response.json()
        })
        .then(data => {
            localStorage.setItem(key, JSON.stringify({ time: Date.now(), data: data }))
            return data
        })
}


export async function getOrCachePlayerMugImg(uuid: Uuid, size: number = 32): Promise<string> {
    let id = uuid.replaceAll("-", "")
    let key = `img/face:${id}:${size}`

    try {
        let cached: CachedPlayerMug = JSON.parse(localStorage.getItem(key))
        if (cached) {
            if (cached.time + CACHE_TTL >= Date.now()) {
                return cached.data
            } else {
                localStorage.removeItem(key)
            }
        }
    } catch {} // catch and ignore failed parsing of json, we just fetch again


    return fetch(`https://mineskin.eu/helm/${id}/${size}.png`)
        .then(response => {
            if (!response.ok) throw new Error(`couldnt fetch face of user with key ${key} (status: ${response.status} ${response.statusText})`)
            return response.blob()
        })
        .then(blob => new Promise((resolve, reject) => {
            let r = new FileReader()
            r.onload = () => resolve(r.result)
            r.onerror = reject
            r.readAsDataURL(blob)
        }))
        .then((data: string) => {
            localStorage.setItem(key, JSON.stringify({ time: Date.now(), data: data }))
            return data
        })
}

export async function playerNameFromUuid(uuid: Uuid): Promise<string> {
    try {
        return await getOrCachePlayerProfile(uuid)
        .then(data => {
            return data.name
        })
    } catch (e) {}
}