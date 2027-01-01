type Uuid = string
type Identifier = string

// todo: sort everything out (why are they all here?)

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

class PlayerUsedTotemDuelNotification extends DuelNotification {
    player: Uuid
    time: number
}

class PlayerEliminatedDuelNotification extends DuelNotification {
    player: Uuid
    time: number
}

class TeamEliminatedDuelNotification extends DuelNotification {
    team: Identifier
    time: number
}