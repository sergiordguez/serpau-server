-- Esquema inicial de serpau. Vive en el esquema "serpau", que Supabase no expone por PostgREST.

create table persona (
    id     smallint primary key,
    nombre text not null unique
);

insert into persona (id, nombre) values (1, 'Ser'), (2, 'Pau');

create table lugar (
    id        uuid primary key,
    nombre    text not null,
    categoria text not null check (categoria in ('RESTAURANTE', 'CAFETERIA', 'OTRO')),
    direccion text,
    latitud   double precision not null check (latitud between -90 and 90),
    longitud  double precision not null check (longitud between -180 and 180),
    creado_en timestamptz not null default now()
);

create index lugar_categoria_idx on lugar (categoria);

create table visita (
    id        uuid primary key,
    lugar_id  uuid not null references lugar (id) on delete cascade,
    fecha     date not null,
    nota      text,
    creado_en timestamptz not null default now()
);

create index visita_lugar_fecha_idx on visita (lugar_id, fecha desc);

create table resena (
    id             uuid primary key,
    visita_id      uuid not null references visita (id) on delete cascade,
    persona_id     smallint not null references persona (id),
    puntuacion     smallint not null check (puntuacion between 1 and 5),
    precio         smallint check (precio between 1 and 4),
    texto          text,
    creado_en      timestamptz not null default now(),
    actualizado_en timestamptz not null default now(),
    unique (visita_id, persona_id)
);

create table album (
    id              uuid primary key,
    titulo          text not null,
    descripcion     text,
    fecha           date,
    portada_foto_id uuid,
    creado_en       timestamptz not null default now()
);

create table foto (
    id             uuid primary key,
    album_id       uuid not null references album (id) on delete cascade,
    ruta           text not null,
    ruta_miniatura text not null,
    ancho          integer not null check (ancho > 0),
    alto           integer not null check (alto > 0),
    tomada_en      timestamptz,
    latitud        double precision check (latitud between -90 and 90),
    longitud       double precision check (longitud between -180 and 180),
    lugar_id       uuid references lugar (id) on delete set null,
    creado_en      timestamptz not null default now()
);

create index foto_album_orden_idx on foto (album_id, tomada_en, creado_en);
create index foto_lugar_idx on foto (lugar_id);

alter table album
    add constraint album_portada_foto_fk
    foreign key (portada_foto_id) references foto (id) on delete set null;

create table deseo (
    id          uuid primary key,
    titulo      text not null,
    notas       text,
    lugar_id    uuid references lugar (id) on delete set null,
    cumplido_en date,
    creado_en   timestamptz not null default now()
);

create index deseo_pendiente_idx on deseo (creado_en desc) where cumplido_en is null;
create index deseo_lugar_pendiente_idx on deseo (lugar_id) where cumplido_en is null;

-- Defensivo: sin políticas, nadie accede con las claves públicas de Supabase
alter table persona enable row level security;
alter table lugar   enable row level security;
alter table visita  enable row level security;
alter table resena  enable row level security;
alter table album   enable row level security;
alter table foto    enable row level security;
alter table deseo   enable row level security;
