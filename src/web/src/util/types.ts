type Uuid = string
type Identifier = string


class JsonDuelStat {
    uuid: Uuid
    kills: number
    deaths: number
    totem_pops: number
    games_played: number
    wins: number
}

abstract class DuelNotification {
    type: Identifier
}

class PlayerDiedDuelNotification extends DuelNotification {
    player: Uuid
    time: number
    killer: Uuid | null
}