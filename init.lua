box.cfg {
    listen = 3301
}

box.schema.user.create(os.getenv('TARANTOOL_USER') or 'app_user', {password = os.getenv('TARANTOOL_PASSWORD') or 'pass', if_not_exists = true})
local kv_space = box.schema.space.create('KV', {if_not_exists = true})
box.schema.user.grant('app_user', 'read,write', 'space', 'KV', {if_not_exists = true})
box.schema.user.grant('app_user', 'execute', 'universe', nil, {if_not_exists = true})

kv_space:format({
    {name = 'key', type = 'string'},
    {name = 'value', type = 'varbinary', is_nullable = true}
})

kv_space:create_index('primary', {
    type = 'tree',
    parts = {'key'},
    if_not_exists = true
})