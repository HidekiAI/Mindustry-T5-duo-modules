schematic
    name = "Module B - T4-T5 + Cryo (Zenith)"
    description = """
    3x3 payload conveyor input into T4 -> T5 reconstructors with 3x cryofluid
    mixers, vault buffer, and @zenith core hauler logic.
    """
    target = 8

    # 3x3 Payload Conveyor input at x=0..2, y=3..5 (center 1, 4)
    pin: @payload-conveyor at (1, 4) facing 0

    # T4 Exponential Reconstructor (7x7) at x=3..9, y=1..7 (center 6, 4)
    t4: @exponential-reconstructor at (6, 4) facing 0

    # T5 Tetrative Reconstructor (9x9) at x=10..18, y=0..8 (center 14, 4)
    t5: @tetrative-reconstructor at (14, 4) facing 0

    # Vault (3x3) at x=5..7, y=8..10 (center 6, 9)
    vault2: @vault at (6, 9)

    # 3x Cryofluid Mixers (3x2 each) along y=9..10
    cryo_a: @cryofluid-mixer at (9, 9)
    cryo_b: @cryofluid-mixer at (12, 9)
    cryo_c: @cryofluid-mixer at (15, 9)

    # Unfiltered unloaders feeding T4, T5, and Cryofluid Mixers
    @unloader at (5, 7)
    @unloader at (7, 7)
    @unloader at (8, 9)
    @unloader at (11, 9)

    # Message & Logic Processor
    msg2: @message at (18, 10)
    proc2: @logic-processor at (17, 10)
        links vault2 msg2
        mlog = """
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
