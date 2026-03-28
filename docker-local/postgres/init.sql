create extension if not exists "uuid-ossp";

create table if not exists notification_template (
	id uuid not null default uuid_generate_v4(),
	name text not null,
	channel text not null,
	content text not null,
	checksum text not null,
	title text,
  ext_template_id text,
  ext_published_at timestamptz,
	created_at timestamptz not null default now(),
	updated_at timestamptz not null default now(),
	constraint notification_template__id__pk primary key (id),
	constraint notification_template___name__channel__uk unique (name, channel),
	constraint notification_template__ext_template__uk unique (ext_template_id)
);

create table if not exists notification_template_attr (
	id uuid not null default uuid_generate_v4(),
	template_id uuid not null,
	name text not null,
	value text not null,
	constraint notification_template_attr__id__pk primary key (id),
	constraint notification_template_attr__template__fk foreign key (template_id)
	    references notification_template (id),
	constraint notification_template_attr__template_name__uk unique (template_id, name)
);

create table if not exists inbox_notification (
	id uuid not null default uuid_generate_v4(),
	recipient_id text not null,
	subject text not null,
	message text not null,
	is_acknowledged boolean not null default false,
	created_at timestamptz default now() not null,
	updated_at timestamptz default now() not null,
	constraint inbox_notification__id__pk primary key (id)
);
