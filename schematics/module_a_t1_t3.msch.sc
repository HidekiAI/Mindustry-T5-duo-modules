schematic
    name = "Module A - T1-T3 + Payload Out (Zenith)"
    description = """
        T1 -> T2 -> T3 with 3x3 payload conveyor output, vault buffer,
        cryofluid mixer, and @zenith core hauler logic.
    """
    target = 8

    // Bottom-left anchor coordinates in Schemacode (no overlaps)
    // T1 (3x3): x=0..2, y=1..3, facing east
    t1: @air-factory at (0, 1) facing east
    // T2 Additive Reconstructor (3x3): x=3..5, y=1..3, facing east
    t2: @additive-reconstructor at (3, 1) facing east
    // T3 Multiplicative Reconstructor (5x5): x=6..10, y=0..4, facing east
    t3: @multiplicative-reconstructor at (6, 0) facing east
    // 3x3 Payload Conveyor: x=11..13, y=1..3, facing east
    pout: @payload-conveyor at (11, 1) facing east

    // Cryofluid Mixer (2x2): x=0..1, y=4..5
    cryo1: @cryofluid-mixer at (0, 4)
    // Vault (3x3): x=3..5, y=5..7
    vault1: @vault at (3, 5)

    // Unfiltered unloaders feeding T2, T3, and Cryofluid Mixer
    @unloader at (3, 4)
    @unloader at (5, 4)
    @unloader at (2, 5)

    // Message (1x1) at (6, 5) & Logic Processor (2x2) at x=7..8, y=5..6
    message1: @message at (6, 5)
    proc1: @logic-processor at (7, 5) processor
        links
            vault1
            message1
        end
        mlog = """
# Module A Zenith Hauler
# link 0 = @vault (vault1 at 3, 5..5, 7)
# link 1 = @message (message1 at 7, 5)
getlink vault 0
getlink msg 1

# Unique flag from processor coordinates so multiple processors don't fight over 1 Zenith
op mul flag @thisy 1000
op add flag flag @thisx
op add flag flag 1

loop:
# 1. Verify we hold a live, un-hijacked @zenith
jump bind equal unit null
sensor dead unit @dead
jump bind equal dead 1
sensor uflag unit @flag
jump bind notEqual uflag flag
jump check_cargo always

bind:
ubind @zenith
jump no_zenith equal @unit null
sensor ctrl @unit @controlled
jump loop notEqual ctrl 0
ucontrol flag flag
set unit @unit
jump check_cargo always

no_zenith:
print "Mod A: need @zenith"
printflush msg
jump loop always

# 2. If Zenith is already holding items, fly to Vault (link 0) and drop them
check_cargo:
sensor amt unit @totalItems
jump drop greaterThan amt 0

# 3. Locate core and pick the item with the largest deficit
ulocate building core false @copper cx cy found core
jump loop equal found false
set bestItem null
set bestDef 0

# Check @titanium first (feeds T3 + Cryofluid Mixer)
sensor v vault @titanium
op sub d 320 v
sensor c core @titanium
jump chk_si lessThan d 1
jump chk_si lessThan c 80
set bestDef d
set bestItem @titanium

chk_si:
sensor v vault @silicon
op sub d 320 v
sensor c core @silicon
jump chk_gr lessThanEq d bestDef
jump chk_gr lessThan c 80
set bestDef d
set bestItem @silicon

chk_gr:
sensor v vault @graphite
op sub d 320 v
sensor c core @graphite
jump chk_mg lessThanEq d bestDef
jump chk_mg lessThan c 80
set bestDef d
set bestItem @graphite

chk_mg:
sensor v vault @metaglass
op sub d 240 v
sensor c core @metaglass
jump chk_ld lessThanEq d bestDef
jump chk_ld lessThan c 80
set bestDef d
set bestItem @metaglass

chk_ld:
sensor v vault @lead
op sub d 240 v
sensor c core @lead
jump chk_cp lessThanEq d bestDef
jump chk_cp lessThan c 80
set bestDef d
set bestItem @lead

chk_cp:
sensor v vault @copper
op sub d 240 v
sensor c core @copper
jump fetch lessThanEq d bestDef
jump fetch lessThan c 80
set bestDef d
set bestItem @copper

fetch:
jump idle equal bestItem null
ucontrol approach cx cy 6
ucontrol itemTake core bestItem 80
print "Mod A fetch: "
print bestItem
printflush msg
jump loop always

drop:
sensor vx vault @x
sensor vy vault @y
ucontrol approach vx vy 6
ucontrol itemDrop vault 80
print "Mod A drop"
printflush msg
jump loop always

idle:
sensor vx vault @x
sensor vy vault @y
ucontrol approach vx vy 10
print "Mod A stocked"
printflush msg
jump loop always
"""
    end
end
