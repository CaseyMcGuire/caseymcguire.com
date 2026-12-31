-- The index made nearest-passage search approximate: it finds its closest candidates first and
-- only then applies a filter, so a search limited to some assets could return too few passages,
-- or none. Without it Postgres compares the query against every candidate, which is exact and
-- took about 50 ms for 20,000 passages when measured. Add an index back only when that is too slow.
DROP INDEX "asset_chunk_embedding_idx";
