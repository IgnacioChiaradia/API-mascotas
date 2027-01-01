insert into tipos_mascota (nombre) values ('PERRO');
insert into tipos_mascota (nombre) values ('GATO');

insert into mascotas (nombre, tipo_mascota_id, edad, disponible)
select 'Luna', id, 2, true from tipos_mascota where nombre = 'PERRO';

insert into mascotas (nombre, tipo_mascota_id, edad, disponible)
select 'Michi', id, 1, false from tipos_mascota where nombre = 'GATO';

insert into mascotas (nombre, tipo_mascota_id, edad, disponible)
select 'Rocky', id, 4, true from tipos_mascota where nombre = 'PERRO';
