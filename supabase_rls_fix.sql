-- Superseded by supabase_setup.sql, which is the canonical schema (this file's
-- policies are included there). Kept for history — no need to run this
-- separately on a fresh database.
-- Run this in Supabase dashboard: SQL Editor → New query → paste → Run
-- Locks down user_progress so users can only read/write their own row.

ALTER TABLE public.user_progress ENABLE ROW LEVEL SECURITY;

-- Each user can only SELECT their own row
CREATE POLICY "progress_select"
    ON public.user_progress FOR SELECT
    USING (auth.uid() = user_id);

-- Each user can only INSERT a row for themselves
CREATE POLICY "progress_insert"
    ON public.user_progress FOR INSERT
    WITH CHECK (auth.uid() = user_id);

-- Each user can only UPDATE their own row, and cannot change the user_id
CREATE POLICY "progress_update"
    ON public.user_progress FOR UPDATE
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

-- No DELETE policy — prevents accidental or malicious data loss
