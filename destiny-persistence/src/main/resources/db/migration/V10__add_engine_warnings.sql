-- V10: the caveats an engine raised, kept with the run that raised them.
--
-- Engines already say when a birth sits on a boundary where two conventions
-- give two charts, but the message was dropped when the result was recorded,
-- so neither the first view nor a later one could show it.
--
-- A JSON object, code to Vietnamese message, in the same TEXT form as
-- evidence.fact_json. NULL means none were raised, or the run predates V10.

ALTER TABLE calculation_engine_results
    ADD COLUMN warnings_json TEXT;
