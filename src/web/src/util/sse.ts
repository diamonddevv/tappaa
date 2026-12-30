import { tappaaSseEndpoint } from "./api";


export const sseHandler = new EventSource(tappaaSseEndpoint())
sseHandler.onmessage = (msg) => {
    let json = JSON.parse(msg.data)
    console.log(`id: ${json.id}, data: ${json.data}`)
}