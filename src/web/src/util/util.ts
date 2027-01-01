

export function ticksToMinsSecs(ticks: number): string {
    let seconds = Math.floor(ticks / 20);

    let secondsLeft = seconds % 60;
    let minutes = Math.floor(seconds / 60);

    let MM = ((minutes     < 10) ? "0" : "") + minutes;
    let SS = ((secondsLeft < 10) ? "0" : "") + secondsLeft;

    return MM + ":" + SS;
}