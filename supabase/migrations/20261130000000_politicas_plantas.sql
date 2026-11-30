-- Regras de acesso à tabela de plantas (RLS).
-- Quem entrou no app vê todas as plantas da comunidade e só cadastra plantas em seu próprio nome.
alter table public.plantas enable row level security;

drop policy if exists "leitura para quem entrou" on public.plantas;
create policy "leitura para quem entrou" on public.plantas
  for select to authenticated using (true);

drop policy if exists "cadastro da propria planta" on public.plantas;
create policy "cadastro da propria planta" on public.plantas
  for insert to authenticated with check (auth.uid()::text = user_id::text);
