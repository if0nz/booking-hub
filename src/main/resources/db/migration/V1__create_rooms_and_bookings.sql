create table room (
	id bigint generated always as identity primary key,
	name text not null unique,
	capacity integer not null constraint positive_capacity check (capacity > 0),
	created_at timestamptz not null default now());

create table booking (
	id bigint generated always as identity primary key,
	room_id bigint not null,
	booked_by text not null,
	start_at timestamptz not null,
	end_at timestamptz not null,
	status text not null default 'CONFIRMED',
	created_at timestamptz not null default now(),
	constraint fk_booking_room foreign key (room_id) references room(id),
	constraint booking_dates check (end_at > start_at),
	constraint booking_status check (status in ('CONFIRMED', 'CANCELLED'))
);

create index booking_room_start
on booking(room_id, start_at);
