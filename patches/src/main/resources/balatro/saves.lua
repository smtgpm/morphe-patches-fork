-- Portable backups contain data only. Never pass an imported document to STR_UNPACK.
local header = 'BalatroSave1\n'
local limit = 8 * 1024 * 1024
local incoming = 'morphe-import.bin'
local state = {}

local function encode(data)
    local parts = {}
    local function put(v, depth)
        assert(depth < 64)
        local kind = type(v)
        if kind == 'table' then
            parts[#parts+1] = '{'
            for k, item in pairs(v) do
                assert(type(k) == 'number' or type(k) == 'string')
                put(k, depth+1)
                put(item, depth+1)
            end
            parts[#parts+1] = '}'
        elseif kind == 'string' then
            parts[#parts+1] = 's' .. #v .. ':' .. v
        elseif kind == 'number' then
            assert(math.abs(v) < math.huge)
            parts[#parts+1] = 'n' .. string.format('%.17g', v) .. ';'
        else
            assert(kind == 'boolean')
            parts[#parts+1] = v and 't' or 'f'
        end
    end
    put(data, 0)
    local body = table.concat(parts)
    assert(#body + #header + 32 <= limit)
    return header .. love.data.hash('sha256', body) .. body
end

local function decode(blob)
    assert(#blob <= limit and blob:sub(1, #header) == header)
    local pos, count = #header + 33, 0
    assert(love.data.hash('sha256', blob:sub(pos)) == blob:sub(#header+1, pos-1))
    local function read(depth)
        count = count + 1
        assert(depth < 64 and count <= 250000)
        local tag = blob:sub(pos, pos)
        pos = pos + 1
        if tag == 't' then return true end
        if tag == 'f' then return false end
        if tag == 's' then
            local stop = assert(blob:find(':', pos, true))
            assert(stop - pos <= 8)
            local length = assert(tonumber(blob:sub(pos, stop-1):match('^%d+$')))
            assert(stop + length <= #blob)
            pos = stop + length + 1
            return blob:sub(stop+1, pos-1)
        end
        if tag == 'n' then
            local stop = assert(blob:find(';', pos, true))
            assert(stop - pos <= 32)
            local value = assert(tonumber(blob:sub(pos, stop-1)))
            assert(math.abs(value) < math.huge)
            pos = stop + 1
            return value
        end
        assert(tag == '{')
        local result = {}
        while blob:sub(pos, pos) ~= '}' do
            local key = read(depth+1)
            assert((type(key) == 'string' or type(key) == 'number') and result[key] == nil)
            result[key] = read(depth+1)
        end
        pos = pos + 1
        return result
    end
    local backup = read(0)
    assert(pos == #blob+1 and type(backup) == 'table')
    assert((backup.pokermon == true) == (MORPHE_POKE_ACTIVE == true))
    local p, meta, run = backup.profile, backup.meta, backup.run
    assert(type(p) == 'table' and not p.deleted and type(meta) == 'table')
    for key, default in pairs(profile_init_table()) do
        assert(type(p[key]) == type(default))
    end
    assert(type(p.MEMORY.deck) == 'string' and type(p.MEMORY.stake) == 'number')
    assert(p.MEMORY.stake >= 1 and p.MEMORY.stake <= 8 and p.MEMORY.stake % 1 == 0)
    assert(p.ver == nil or type(p.ver) == 'number')
    assert(type(p.challenge_progress.completed) == 'table' and type(p.challenge_progress.unlocked) == 'table')
    for _, key in ipairs({'unlocked', 'discovered', 'alerted'}) do
        assert(type(meta[key]) == 'table')
    end
    if run ~= nil then
        assert(type(run) == 'table' and type(run.VERSION) == 'string' and type(run.STATE) == 'number')
        for _, key in ipairs({'GAME', 'BACK', 'BLIND', 'cardAreas', 'tags'}) do
            assert(type(run[key]) == 'table')
        end
        if run.GAME.morphe_content then
            assert(G.MORPHE_CONTENT and G.MORPHE_CONTENT.compatible(run.GAME))
        end
    end
    return backup
end

local function snapshot()
    local slot = G.SETTINGS.profile
    local prefix = slot .. '/'
    local blob = encode{
        pokermon = MORPHE_POKE_ACTIVE or nil,
        profile = G.PROFILES[slot],
        meta = G.FILES[prefix .. 'meta.jkr'],
        run = G.FILES[prefix .. 'save.jkr']
    }
    decode(blob)
    return blob
end

local function write_verified(path, blob)
    assert(love.filesystem.write(path, blob))
    assert(love.filesystem.read(path) == blob)
end

local function content_path(slot)
    return (MORPHE_POKE_ACTIVE and 'morphe-poke-content-' or 'morphe-content-') .. slot .. '.bin'
end

G.FUNCS.morphe_backup_content = function(slot)
    write_verified(content_path(slot), snapshot())
end

local function picker(action)
    assert(love.system.openURL('morphe-save:' .. action .. ':' .. state.slot .. ':' .. love.filesystem.getSaveDirectory()))
end

G.FUNCS.morphe_export = function()
    local ok = pcall(function()
        write_verified('morphe-export.bin', snapshot())
        picker('export')
    end)
    state.pending, state.waiting = nil, false
    state.message = ok and 'Includes progress, unlocks and the last checkpoint.' or 'Could not prepare this save.'
end

G.FUNCS.morphe_import = function()
    state.pending = nil
    if love.filesystem.getInfo(incoming) and not love.filesystem.remove(incoming) then
        state.message = 'Could not clear the last import.'
        state.waiting = false
        return
    end
    state.waiting = pcall(picker, 'import')
    state.message = state.waiting and 'Only .balatro backups from this patch are supported.' or 'Could not open the picker.'
end

local function preview(path)
    local ok, backup = pcall(function()
        local info = assert(love.filesystem.getInfo(path))
        assert(info.size <= limit)
        return decode(assert(love.filesystem.read(path)))
    end)
    state.pending = ok and backup or nil
    state.message = not ok and 'Invalid or incompatible backup.'
        or (backup.run and 'Replace progress and the current run?' or 'Replace progress and clear the current run?')
end

G.FUNCS.morphe_recover_content = function()
    state.waiting = false
    preview(content_path(state.slot))
end

G.FUNCS.morphe_recover = function()
    state.waiting = false
    preview(state.recovery)
end

G.FUNCS.morphe_check_import = function(e)
    if state.waiting and love.filesystem.getInfo(incoming) then
        state.waiting = false
        preview(incoming)
        love.filesystem.remove(incoming)
    end
    e.config.button = state.pending and 'morphe_restore' or nil
    e.config.colour = state.pending and G.C.RED or G.C.UI.BACKGROUND_INACTIVE
end

local function apply(backup)
    local slot = G.SETTINGS.profile
    local prefix = slot .. '/'
    local path = prefix .. 'save.jkr'
    local folder = (MORPHE_POKE_ACTIVE and 'morphe-poke-profiles/' or '') .. slot
    local run_path = folder .. '/save.jkr'
    if backup.run then
        assert(love.filesystem.createDirectory(folder))
        write_verified(run_path, compress_table_to_string(backup.run))
    elseif love.filesystem.getInfo(run_path) then
        assert(love.filesystem.remove(run_path))
    end
    G.ARGS.save_run, G.FILE_HANDLER.run, G.SAVED_GAME = nil, nil, nil
    G.FILES[path] = backup.run
    G.FILES[prefix .. 'profile.jkr'] = backup.profile
    G.FILES[prefix .. 'meta.jkr'] = backup.meta
    G:refresh()
    G:save_progress()
    G.FILE_HANDLER.force = true
end

G.FUNCS.morphe_restore = function()
    if not state.pending or G.SETTINGS.profile ~= state.slot or G.STAGE ~= G.STAGES.MAIN_MENU then return end
    if G.FILE_HANDLER.run or (G.SAVE_HANDLER and (G.SAVE_HANDLER.saving or 0) > 0) then
        state.message = 'Saving in progress. Try again shortly.'
        return
    end
    local ok, previous = pcall(function()
        local blob = snapshot()
        write_verified(state.recovery, blob)
        return decode(blob)
    end)
    if not ok then
        state.message = 'Could not back up this profile. Import cancelled.'
        state.pending = nil
        return
    end
    local restored = pcall(apply, state.pending)
    state.pending = nil
    if restored then
        state.message = 'Save imported. Reopen Saves to undo.'
    elseif pcall(apply, previous) then
        state.message = 'Import failed. Previous save restored.'
    else
        state.message = 'Import failed. Reopen Saves to recover.'
    end
end

G.UIDEF.morphe_saves = function()
    local slot = G.SETTINGS.profile
    state = {slot = slot, recovery = (MORPHE_POKE_ACTIVE and 'morphe-poke-previous-' or 'morphe-previous-') .. slot .. '.bin',
        message = 'Includes progress, unlocks and the last checkpoint.'}
    local rows = {}
    local function label(text, dynamic)
        rows[#rows+1] = {n = G.UIT.R, config = {align = 'cm', padding = 0.1}, nodes = {
            {n = G.UIT.T, config = {text = text, scale = 0.35, colour = G.C.WHITE,
                ref_table = dynamic and state or nil, ref_value = dynamic and 'message' or nil}}
        }}
    end
    local function button(text, action, colour, func)
        rows[#rows+1] = UIBox_button{label = {text}, button = action, colour = colour,
            minw = 5, minh = 0.8, scale = 0.4, func = func}
    end
    label('Profile ' .. slot)
    label(state.message, true)
    button('Export save', 'morphe_export', G.C.BLUE)
    if G.STAGE == G.STAGES.MAIN_MENU then
        button('Import save', 'morphe_import', G.C.GREEN)
        if love.filesystem.getInfo(state.recovery) then
            button('Load previous backup', 'morphe_recover', G.C.ORANGE)
        end
        if love.filesystem.getInfo(content_path(slot)) then
            button('Load pre-pack backup', 'morphe_recover_content', G.C.ORANGE)
        end
        button('Replace profile ' .. slot, 'morphe_restore', G.C.RED, 'morphe_check_import')
    else
        label('Return to the main menu to import a save.')
    end
    return {n = G.UIT.ROOT, config = {align = 'cm', minw = 11.5, padding = 0.12, colour = G.C.CLEAR}, nodes = rows}
end
