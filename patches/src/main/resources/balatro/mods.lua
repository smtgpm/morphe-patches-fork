local last_hand = {
    id = 'last_hand',
    name = 'LastHand',
    preview = 'morphe-last-hand.png',
    description = {
        'See when you are playing the first or last hand of a round.',
        'With one hand left, Last Hand takes priority.'
    },
    options = {
        {key = 'first', label = 'First hand', default = true},
        {key = 'last', label = 'Last hand', default = true},
        {key = 'discard', label = 'First discard', default = false}
    }
}
local mods = {last_hand}

local function settings(mod)
    G.SETTINGS.morphe_mods = G.SETTINGS.morphe_mods or {}
    local values = G.SETTINGS.morphe_mods[mod.id] or {enabled = false}
    G.SETTINGS.morphe_mods[mod.id] = values
    for _, option in ipairs(mod.options) do
        if values[option.key] == nil then values[option.key] = option.default end
    end
    return values
end

local function action_label(label, round, values)
    if values.enabled and round and round.hands_left and round.hands_left > 0 then
        if label.play then
            if values.last and round.hands_left == 1 then return 'Last Hand' end
            if values.first and round.hands_played == 0 then return 'First Hand' end
        elseif values.discard and round.discards_used == 0 then
            return '1st Discard'
        end
    end
    return label.normal
end

G.FUNCS.morphe_action_label = function(e)
    G.FUNCS.set_button_pip(e)
    local label = e.config.ref_table
    label.current = action_label(label, G.GAME.current_round, label.values)
end

-- Keep the game's localized labels and controller bindings on the original buttons.
local action_buttons = create_UIBox_buttons
function create_UIBox_buttons(...)
    local box = action_buttons(...)
    local values = settings(last_hand)
    for _, button in ipairs(box.nodes) do
        local id = button.config.id
        if id == 'play_button' or id == 'discard_button' then
            local config = button.nodes[1].nodes[1].config
            config.ref_table = {normal = config.text, play = id == 'play_button', values = values}
            config.ref_table.current = action_label(config.ref_table, G.GAME.current_round, values)
            config.ref_value = 'current'
            config.func = 'morphe_action_label'
        end
    end
    return box
end

local function page(nodes)
    return {n = G.UIT.ROOT, config = {align = 'cm', padding = 0.12, colour = G.C.CLEAR}, nodes = nodes}
end

local function line(text, scale)
    return {n = G.UIT.R, config = {align = 'cm'}, nodes = {
        {n = G.UIT.T, config = {text = text, scale = scale, colour = G.C.WHITE}}
    }}
end

local function save()
    G:save_settings()
    G.FILE_HANDLER.force = true
end

local function preview(name)
    if not name then return end
    local atlas = G.ASSET_ATLAS[name]
    if not atlas then
        local ok, image = pcall(love.graphics.newImage, name)
        if not ok then return end
        local width, height = image:getDimensions()
        atlas = {name = name, image = image, px = width, py = height}
        G.ASSET_ATLAS[name] = atlas
    end
    local sprite = Sprite(0, 0, 8, 8 * atlas.py / atlas.px, atlas, {x = 0, y = 0})
    sprite.states.collide.can = false
    return {n = G.UIT.R, config = {align = 'cm'}, nodes = {
        {n = G.UIT.O, config = {object = sprite}}
    }}
end

local function details(mod)
    local values = settings(mod)
    local nodes = {line(mod.name, 0.55)}
    for _, text in ipairs(mod.description) do
        nodes[#nodes + 1] = line(text, 0.38)
    end
    nodes[#nodes + 1] = preview(mod.preview)
    local function toggle(key, label)
        return create_toggle{label = label, ref_table = values, ref_value = key, callback = save, scale = 0.8, w = 5}
    end
    nodes[#nodes + 1] = toggle('enabled', 'Enable ' .. mod.name)
    for _, option in ipairs(mod.options) do
        nodes[#nodes + 1] = toggle(option.key, option.label)
    end
    nodes[#nodes + 1] = UIBox_button{label = {'Back to Mods'}, button = 'morphe_mod_list', minw = 4, minh = 0.7}
    return page(nodes)
end

local function show(definition, mod)
    G.FUNCS.change_tab{UIBox = G.OVERLAY_MENU, config = {ref_table = {
        tab_definition_function = definition, tab_definition_function_args = mod
    }}}
end

G.FUNCS.morphe_mod_list = function()
    show(G.UIDEF.morphe_mods)
end

G.FUNCS.morphe_mod_details = function(e)
    for _, mod in ipairs(mods) do
        if mod.id == e.config.id then show(details, mod) return end
    end
end

G.UIDEF.morphe_mods = function()
    local nodes = {}
    for _, mod in ipairs(mods) do
        local enabled = settings(mod).enabled
        nodes[#nodes + 1] = UIBox_button{
            label = {mod.name, enabled and 'Enabled' or 'Disabled'}, id = mod.id,
            button = 'morphe_mod_details', minw = 6, minh = 1.2,
            colour = enabled and G.C.GREEN or G.C.BLUE
        }
    end
    return page(nodes)
end
