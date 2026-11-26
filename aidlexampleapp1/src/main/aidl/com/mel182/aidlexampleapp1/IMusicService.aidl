package com.mel182.aidlexampleapp1;

import com.mel182.aidlexampleapp1.ISongNameChangedCallback;

interface IMusicService {
    void next();
    void previous();
    String getCurrentSongName();

    void registerCallback(ISongNameChangedCallback callback);
    void unregisterCallback(ISongNameChangedCallback callback);

}