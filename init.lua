box.cfg{
    listen = 3301,
    memtx_memory = 1 * 1024 * 1024 * 1024
}

local db_user = os.getenv('TARANTOOL_USER') or 'app_user'
local db_pass = os.getenv('TARANTOOL_PASSWORD') or 'pass'

box.schema.user.create(db_user, {password = db_pass, if_not_exists = true})

local kv_space = box.schema.space.create('KV', {if_not_exists = true})

box.schema.user.grant(db_user, 'read,write', 'space', 'KV', {if_not_exists = true})
box.schema.user.grant(db_user, 'execute', 'universe', nil, {if_not_exists = true})

kv_space:format({
    {name = 'key', type = 'string'},
    {name = 'value', type = 'varbinary', is_nullable = true}
})

kv_space:create_index('primary', {
    type = 'tree',
    parts = {'key'},
    if_not_exists = true
})