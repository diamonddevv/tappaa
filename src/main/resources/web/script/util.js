// i hate weakly typing things
// i should just write this in typescript
// but im gonna redo it later anyway
// in a real web framework
// instead of shitting onto my hands and writing it like this

const CACHE_TTL = 24 * 60 * 60 * 1000 // 24h

async function getOrCachePlayerProfile(uuid) {
    let id = uuid.replaceAll("-", "")
    let key = `profile:${id}`

    try {
        let cached = JSON.parse(localStorage.getItem(key))
        if (cached) {
            if (cached.time + CACHE_TTL >= Date.now()) {
                return cached.data;
            } else {
                localStorage.removeItem(key)
            }
        }
    } catch {}


    return fetch(`https://mineskin.eu/profile/${id}.json`)
        .then(response => {
            if (!response.ok) throw new Error(`couldnt fetch profile of user with key ${key} (status: ${response.status} ${response.statusText}`)
            return response.json()
        })
        .then(data => {
            localStorage.setItem(key, JSON.stringify({ time: Date.now(), data: data }))
            return data
        })
}


async function getOrCachePlayerMugImg(uuid, size = 32) {
    let id = uuid.replaceAll("-", "")
    let key = `img/face:${id}:${size}`

    try {
        let cached = JSON.parse(localStorage.getItem(key))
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
        .then(data => {
            localStorage.setItem(key, JSON.stringify({ time: Date.now(), data: data }))
            return data
        })
}

async function playerNameFromUuid(uuid) {
    return await getOrCachePlayerProfile(uuid)
        .then(data => {
            return data.name
        })
}

function playerElementWithFace(uuid, size = 32) {

    let span = document.createElement("span")
    span.className = "playerNameSpan"

    let img = document.createElement("img")
    img.className = "playerImg"
    img.width = size
    img.height = size

    getOrCachePlayerMugImg(uuid, size)
        .then(src => {
            img.src = src
        })
        .catch(() => {}) // do nothing if it screws up


    let innerSpan = document.createElement("span")
    playerNameFromUuid(uuid).then(name => {
        innerSpan.innerText = name
    })

    span.append(img)
    span.append(innerSpan)

    return span
}