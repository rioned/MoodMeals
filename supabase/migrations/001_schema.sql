-- MoodMeals schema. Everything lives in the dedicated "moodmeals" tables (prefix mm_)
-- so it can safely share a Supabase project with other data.

create table if not exists mm_moods (
  id text primary key,
  label text not null,
  emoji text not null,
  description text not null,
  sort_order int not null default 0
);

create table if not exists mm_recipes (
  id bigint generated always as identity primary key,
  title text not null,
  description text not null default '',
  emoji text not null default '🍽️',
  image_url text,
  meal_type text not null check (meal_type in ('breakfast','lunch','dinner','snack')),
  diet text not null default 'any' check (diet in ('any','vegetarian','vegan')),
  prep_minutes int not null default 15,
  calories int not null default 400,
  servings int not null default 2,
  ingredients jsonb not null default '[]',   -- [{"name":"Egg","quantity":"2"}]
  steps jsonb not null default '[]',         -- ["Step one", ...]
  why_it_helps text not null default '',
  created_at timestamptz not null default now()
);

create table if not exists mm_recipe_moods (
  recipe_id bigint references mm_recipes(id) on delete cascade,
  mood_id text references mm_moods(id) on delete cascade,
  primary key (recipe_id, mood_id)
);

create table if not exists mm_profiles (
  user_id uuid primary key references auth.users(id) on delete cascade,
  display_name text,
  diet text not null default 'any' check (diet in ('any','vegetarian','vegan')),
  updated_at timestamptz not null default now()
);

create table if not exists mm_favorites (
  user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  recipe_id bigint not null references mm_recipes(id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (user_id, recipe_id)
);

create table if not exists mm_meal_plans (
  id bigint generated always as identity primary key,
  user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  recipe_id bigint not null references mm_recipes(id) on delete cascade,
  plan_date date not null,
  meal_type text not null check (meal_type in ('breakfast','lunch','dinner','snack')),
  created_at timestamptz not null default now(),
  unique (user_id, plan_date, meal_type)
);

create table if not exists mm_mood_logs (
  id bigint generated always as identity primary key,
  user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  mood_id text not null references mm_moods(id),
  note text,
  logged_at timestamptz not null default now()
);

create table if not exists mm_grocery_items (
  id bigint generated always as identity primary key,
  user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  name text not null,
  quantity text not null default '',
  checked boolean not null default false,
  created_at timestamptz not null default now()
);

create index if not exists mm_meal_plans_user_date on mm_meal_plans(user_id, plan_date);
create index if not exists mm_mood_logs_user on mm_mood_logs(user_id, logged_at desc);
create index if not exists mm_grocery_user on mm_grocery_items(user_id);

-- Row level security
alter table mm_moods enable row level security;
alter table mm_recipes enable row level security;
alter table mm_recipe_moods enable row level security;
alter table mm_profiles enable row level security;
alter table mm_favorites enable row level security;
alter table mm_meal_plans enable row level security;
alter table mm_mood_logs enable row level security;
alter table mm_grocery_items enable row level security;

drop policy if exists "moods readable" on mm_moods;
create policy "moods readable" on mm_moods for select to anon, authenticated using (true);
drop policy if exists "recipes readable" on mm_recipes;
create policy "recipes readable" on mm_recipes for select to anon, authenticated using (true);
drop policy if exists "recipe_moods readable" on mm_recipe_moods;
create policy "recipe_moods readable" on mm_recipe_moods for select to anon, authenticated using (true);

drop policy if exists "own profile" on mm_profiles;
create policy "own profile" on mm_profiles for all to authenticated
  using (user_id = auth.uid()) with check (user_id = auth.uid());
drop policy if exists "own favorites" on mm_favorites;
create policy "own favorites" on mm_favorites for all to authenticated
  using (user_id = auth.uid()) with check (user_id = auth.uid());
drop policy if exists "own meal plans" on mm_meal_plans;
create policy "own meal plans" on mm_meal_plans for all to authenticated
  using (user_id = auth.uid()) with check (user_id = auth.uid());
drop policy if exists "own mood logs" on mm_mood_logs;
create policy "own mood logs" on mm_mood_logs for all to authenticated
  using (user_id = auth.uid()) with check (user_id = auth.uid());
drop policy if exists "own grocery" on mm_grocery_items;
create policy "own grocery" on mm_grocery_items for all to authenticated
  using (user_id = auth.uid()) with check (user_id = auth.uid());

-- Auto-create a profile on signup
create or replace function mm_handle_new_user() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  insert into mm_profiles(user_id, display_name)
  values (new.id, coalesce(new.raw_user_meta_data->>'display_name', split_part(new.email,'@',1)))
  on conflict do nothing;
  return new;
end $$;

drop trigger if exists mm_on_auth_user_created on auth.users;
create trigger mm_on_auth_user_created after insert on auth.users
  for each row execute function mm_handle_new_user();
