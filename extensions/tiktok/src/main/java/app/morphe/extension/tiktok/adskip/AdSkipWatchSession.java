package app.morphe.extension.tiktok.adskip;

import java.lang.ref.WeakReference;

/** A temporary Watch it exception, owned by one visit to one video on one player. */
final class AdSkipWatchSession {
    final String aid;
    private final WeakReference<Object> player;
    private Override watched;

    AdSkipWatchSession(String aid, Object player) {
        this.aid = aid;
        this.player = new WeakReference<>(player);
    }

    AdSkipWatchSession visit(String aid, Object player) {
        return this.aid.equals(aid) && this.player.get() == player
                ? this : new AdSkipWatchSession(aid, player);
    }

    interface ReplaySeek { boolean seek(); }

    boolean replay(AdSkipWatchSession notice, long id, long start, long end,
            ReplaySeek seek) {
        if (notice != this) return false;
        Override previous = watched;
        watched = new Override(id, start, end);
        boolean accepted = false;
        try {
            accepted = seek.seek();
            return accepted;
        } finally {
            if (!accepted) watched = previous;
        }
    }

    boolean allows(long id, long start, long end) {
        return watched != null && AdSkipPlayback.isWatchOverride(watched.id, watched.start, watched.end,
                id, start, end);
    }

    private static final class Override {
        final long id, start, end;

        Override(long id, long start, long end) {
            this.id = id;
            this.start = start;
            this.end = end;
        }
    }
}
