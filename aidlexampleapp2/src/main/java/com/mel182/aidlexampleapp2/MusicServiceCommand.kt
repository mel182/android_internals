package com.mel182.aidlexampleapp2

enum class MusicServiceCommand(val what: Int) {
    NEXT(0),
    PREVIOUS(1),
    REGISTER(2),
    UNREGISTER(3)
}