import { tappaaSseEndpoint } from "./api";


export const sseHandler = new EventSource(tappaaSseEndpoint())