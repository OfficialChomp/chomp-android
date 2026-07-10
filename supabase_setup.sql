-- Chomp — canonical Supabase schema
-- Run this in your Supabase dashboard: SQL Editor → New query → paste → Run.
-- Idempotent: safe to re-run on an existing database (tables use IF NOT EXISTS,
-- policies are dropped and recreated). This is the single source of truth for
-- schema — supabase_friends_setup.sql and supabase_rls_fix.sql are historical
-- snapshots of the same tables/policies defined below and do not need to be
-- run separately on a fresh database.

-- ── user_progress ────────────────────────────────────────────────────────────
-- Backs UserProgressRepository.kt. One row per user; XP/streak/health/hearts
-- timer and completed-content sets are upserted on every gameplay change.

CREATE TABLE IF NOT EXISTS public.user_progress (
    user_id               UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    xp                    INT         NOT NULL DEFAULT 0,
    streak                INT         NOT NULL DEFAULT 0,
    health                INT         NOT NULL DEFAULT 5 CHECK (health BETWEEN 0 AND 5),
    next_health_regen_at  BIGINT      NOT NULL DEFAULT 0,
    completed_games       TEXT[]      NOT NULL DEFAULT '{}',
    completed_lessons     TEXT[]      NOT NULL DEFAULT '{}',
    completed_recipes     TEXT[]      NOT NULL DEFAULT '{}',
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE public.user_progress ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "progress_select" ON public.user_progress;
CREATE POLICY "progress_select"
    ON public.user_progress FOR SELECT
    USING (auth.uid() = user_id);

DROP POLICY IF EXISTS "progress_insert" ON public.user_progress;
CREATE POLICY "progress_insert"
    ON public.user_progress FOR INSERT
    WITH CHECK (auth.uid() = user_id);

DROP POLICY IF EXISTS "progress_update" ON public.user_progress;
CREATE POLICY "progress_update"
    ON public.user_progress FOR UPDATE
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

-- No DELETE policy — prevents accidental or malicious data loss.

-- Keep updated_at current on every upsert.
CREATE OR REPLACE FUNCTION public.set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS user_progress_set_updated_at ON public.user_progress;
CREATE TRIGGER user_progress_set_updated_at
    BEFORE UPDATE ON public.user_progress
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

-- ── user_achievements ────────────────────────────────────────────────────────
-- Backs BadgeSyncRepository.kt. Badge *unlock state* is always recomputed from
-- user_progress (xp/streak/completed sets) via AchievementRepository — this
-- table only remembers WHEN each badge was first earned, so the Achievements
-- screen doesn't show "today" for a badge earned weeks ago. Keyed by badge id
-- (AchievementRepository.allBadges ids) -> ISO date string first earned.

CREATE TABLE IF NOT EXISTS public.user_achievements (
    user_id      UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    badge_dates  JSONB       NOT NULL DEFAULT '{}'::jsonb,
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE public.user_achievements ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "achievements_select" ON public.user_achievements;
CREATE POLICY "achievements_select"
    ON public.user_achievements FOR SELECT
    USING (auth.uid() = user_id);

DROP POLICY IF EXISTS "achievements_insert" ON public.user_achievements;
CREATE POLICY "achievements_insert"
    ON public.user_achievements FOR INSERT
    WITH CHECK (auth.uid() = user_id);

DROP POLICY IF EXISTS "achievements_update" ON public.user_achievements;
CREATE POLICY "achievements_update"
    ON public.user_achievements FOR UPDATE
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

DROP TRIGGER IF EXISTS user_achievements_set_updated_at ON public.user_achievements;
CREATE TRIGGER user_achievements_set_updated_at
    BEFORE UPDATE ON public.user_achievements
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

-- ── user_profiles ────────────────────────────────────────────────────────────
-- Backs FriendRepository.kt. Public-readable profile used for friend search.

CREATE TABLE IF NOT EXISTS public.user_profiles (
    user_id      UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    display_name TEXT NOT NULL DEFAULT '',
    xp           INT  NOT NULL DEFAULT 0,
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE public.user_profiles ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "read_profiles" ON public.user_profiles;
CREATE POLICY "read_profiles"
    ON public.user_profiles FOR SELECT USING (true);

DROP POLICY IF EXISTS "upsert_own" ON public.user_profiles;
CREATE POLICY "upsert_own"
    ON public.user_profiles FOR ALL USING (auth.uid() = user_id);

-- ── friendships ───────────────────────────────────────────────────────────────
-- Backs FriendRepository.kt. Directed request row; status flips to 'accepted'.

CREATE TABLE IF NOT EXISTS public.friendships (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    requester_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    addressee_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    status       TEXT NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'accepted')),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(requester_id, addressee_id),
    CHECK(requester_id != addressee_id)
);

ALTER TABLE public.friendships ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "parties_read" ON public.friendships;
CREATE POLICY "parties_read"
    ON public.friendships FOR SELECT
    USING (auth.uid() = requester_id OR auth.uid() = addressee_id);

DROP POLICY IF EXISTS "requester_insert" ON public.friendships;
CREATE POLICY "requester_insert"
    ON public.friendships FOR INSERT
    WITH CHECK (auth.uid() = requester_id);

DROP POLICY IF EXISTS "addressee_accept" ON public.friendships;
CREATE POLICY "addressee_accept"
    ON public.friendships FOR UPDATE
    USING (auth.uid() = addressee_id)
    WITH CHECK (auth.uid() = addressee_id);

DROP POLICY IF EXISTS "parties_delete" ON public.friendships;
CREATE POLICY "parties_delete"
    ON public.friendships FOR DELETE
    USING (auth.uid() = requester_id OR auth.uid() = addressee_id);

-- RLS alone can't compare an UPDATE's new row against its old row, so
-- "addressee_accept" above (USING/WITH CHECK auth.uid() = addressee_id) cannot
-- stop the addressee from also rewriting requester_id to an arbitrary user in
-- the same PATCH — forging an "accepted" friendship against a non-consenting
-- victim. Lock both party columns immutable after insert via trigger instead.
CREATE OR REPLACE FUNCTION public.friendships_lock_parties()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.requester_id IS DISTINCT FROM OLD.requester_id
        OR NEW.addressee_id IS DISTINCT FROM OLD.addressee_id THEN
        RAISE EXCEPTION 'requester_id and addressee_id cannot be changed after creation';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = public;

DROP TRIGGER IF EXISTS friendships_lock_parties_trigger ON public.friendships;
CREATE TRIGGER friendships_lock_parties_trigger
    BEFORE UPDATE ON public.friendships
    FOR EACH ROW EXECUTE FUNCTION public.friendships_lock_parties();