-- Las ciudades de los viajes se guardan como lugares de categoría CIUDAD

alter table lugar drop constraint lugar_categoria_check;

alter table lugar
    add constraint lugar_categoria_check
    check (categoria in ('RESTAURANTE', 'CAFETERIA', 'OTRO', 'CIUDAD'));
