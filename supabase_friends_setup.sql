-- Superseded by supabase_setup.sql, which is the canonical schema (this file's
-- tables/policies are included there). Kept for history — no need to run this
-- separately on a fresh database.
-- Run this in your Supabase dashboard: SQL Editor → New query → paste → Run

-- Public profiles table (needed for friend search)
CREATE TABLE IF NOT EXISTS public.user_profiles (
    user_id      UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    display_name TEXT NOT NULL DEFAULT '',
    xp           INT  NOT NULL DEFAULT 0,
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE public.user_profiles ENABLE ROW LEVEL SECURITY;

CREATE POLICY "read_profiles"
    ON public.user_profiles FOR SELECT USING (true);

CREATE POLICY "upsert_own"
    ON public.user_profiles FOR ALL USING (auth.uid() = user_id);

-- Friendships table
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

CREATE POLICY "parties_read"
    ON public.friendships FOR SELECT
    USING (auth.uid() = requester_id OR auth.uid() = addressee_id);

CREATE POLICY "requester_insert"
    ON public.friendships FOR INSERT
    WITH CHECK (auth.uid() = requester_id);

CREATE POLICY "addressee_accept"
    ON public.friendships FOR UPDATE
    USING (auth.uid() = addressee_id);

CREATE POLICY "parties_delete"
    ON public.friendships FOR DELETE
    USING (auth.uid() = requester_id OR auth.uid() = addressee_id);
