
const FACE_MUG_TTL = 24 * 60 * 60 * 1000 // 24h

function getOrCachePlayerMugImg(uuid, size = 32) {
    let id = uuid.replace("/-/g", "")
    let key = `img/face:${id}:${size}`

    try {
        let cached = JSON.parse(localStorage.getItem(key))
        if (cached) {
            if (Date.now() - cached.time < FACE_MUG_TTL) {
                return Promise.resolve(cached.data)
            } else {
                localStorage.removeItem(key)
            }
        }
    } catch {} // catch and ignore failed parsing of json, we just fetch again

    const _ = (async () => {
        let response = await fetch(`https://mineskin.eu/helm/${id}/${size}.png`)
        if (!response.ok) throw new Error(`couldnt fetch face of user with key ${key} (status: ${response.status} ${response.statusText})`)

        let blob = await response.blob()
        let data = await new Promise((resolve, reject) => {
            const r = new FileReader();
            r.onload = () => resolve(r.result)
            r.onerror = reject

            r.readAsDataURL(blob)
        })

        try {
            localStorage.setItem(key, JSON.stringify({ time: Date.now(), data }))
        } catch {}
    })() // call it immediately because idk i guess you can do that in javascript

    return localStorage.getItem(key)
}

function playerNameFromUuid(uuid) {
    return fetch(`/api/server/players/name_from_uuid?uuid=${uuid}`)
        .then(d => d.json())
        .then(d => {
            if (!d.success)
                throw new Error(d.err)

            return d.name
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