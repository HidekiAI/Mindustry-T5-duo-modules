schematic
    name = "Module B - T4-T5 + Cryo (Zenith)"
    description = """
        3x3 payload conveyor input into T4 -> T5 reconstructors with
        3x cryofluid mixers, vault buffer, and @zenith core hauler logic.
    """
    target = 8

    // Bottom-left anchor coordinates in Schemacode (no overlaps)
    // 3x3 Payload Conveyor input: x=0..2, y=3..5, facing east
    pin: @payload-conveyor at (0, 3) facing east
    // T4 Exponential Reconstructor (7x7): x=3..9, y=1..7, facing east
    t4: @exponential-reconstructor at (3, 1) facing east
    // T5 Tetrative Reconstructor (9x9): x=10..18, y=0..8, facing east
    t5: @tetrative-reconstructor at (10, 0) facing east

    // Vault (3x3): x=3..5, y=8..10
    vault1: @vault at (3, 8)

    // 3x Cryofluid Mixers (2x2 each) along top edge
    cryo_a: @cryofluid-mixer at (6, 8)
    cryo_b: @cryofluid-mixer at (8, 8)
    cryo_c: @cryofluid-mixer at (10, 9)

    // Unfiltered unloaders
    @unloader at (6, 10)
    @unloader at (8, 10)
    @unloader at (12, 9)

    // Message (1x1) at (13, 9) & Logic Processor (2x2) at x=14..15, y=9..10
    message1: @message at (13, 9)
    proc1: @logic-processor at (14, 9) processor
        links
            vault1
            message1
        end
        mlog = """
# Module B Zenith Hauler
# link 0 = @vault (vault1 at 3, 7..5, 9)
# link 1 = @message (message1 at 8, 7)
getlink vault 0
getlink msg 1

op mul flag @thisy 1000
op add flag flag @thisx
op add flag flag 2

loop:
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
print "Mod B: need @zenith"
printflush msg
jump loop always

check_cargo:
sensor amt unit @totalItems
jump drop greaterThan amt 0

ulocate building core false @copper cx cy found core
jump loop equal found false
set bestItem null
set bestDef 0

# Target = 640 for Titanium & Silicon (heavy T4/T5 + 3 Cryo Mixers)
sensor v vault @titanium
op sub d 640 v
sensor c core @titanium
jump chk_si lessThan d 1
jump chk_si lessThan c 80
set bestDef d
set bestItem @titanium

chk_si:
sensor v vault @silicon
op sub d 640 v
sensor c core @silicon
jump chk_pl lessThanEq d bestDef
jump chk_pl lessThan c 80
set bestDef d
set bestItem @silicon

chk_pl:
sensor v vault @plastanium
op sub d 480 v
sensor c core @plastanium
jump chk_sg lessThanEq d bestDef
jump chk_sg lessThan c 80
set bestDef d
set bestItem @plastanium

chk_sg:
sensor v vault @surge-alloy
op sub d 400 v
sensor c core @surge-alloy
jump chk_ph lessThanEq d bestDef
jump chk_ph lessThan c 80
set bestDef d
set bestItem @surge-alloy

chk_ph:
sensor v vault @phase-fabric
op sub d 320 v
sensor c core @phase-fabric
jump fetch lessThanEq d bestDef
jump fetch lessThan c 80
set bestDef d
set bestItem @phase-fabric

fetch:
jump idle equal bestItem null
ucontrol approach cx cy 6
ucontrol itemTake core bestItem 80
print "Mod B fetch: "
print bestItem
printflush msg
jump loop always

drop:
sensor vx vault @x
sensor vy vault @y
ucontrol approach vx vy 6
ucontrol itemDrop vault 80
print "Mod B drop"
printflush msg
jump loop always

idle:
sensor vx vault @x
sensor vy vault @y
ucontrol approach vx vy 10
print "Mod B stocked"
printflush msg
jump loop always
"""
    end
end
