schematic
    name = "Module A - T1-T3 + Payload Out (Zenith)"
    description = """
    T1 -> T2 -> T3 with 3x3 payload conveyor output, vault buffer,
    cryofluid mixer, and @zenith core hauler logic.
    """
    target = 8

    # T1 (3x3) at x=0..2, y=2..4 (center 1, 3), facing right (0)
    t1: @air-factory at (1, 3) facing 0

    # T2 Additive Reconstructor (3x3) at x=3..5, y=2..4 (center 4, 3)
    t2: @additive-reconstructor at (4, 3) facing 0

    # T3 Multiplicative Reconstructor (5x5) at x=6..10, y=1..5 (center 8, 3)
    t3: @multiplicative-reconstructor at (8, 3) facing 0

    # 3x3 Payload Conveyor at x=11..13, y=2..4 (center 12, 3)
    pout: @payload-conveyor at (12, 3) facing 0

    # Cryofluid Mixer (3x2) at x=0..2, y=5..6 (center 1, 5)
    cryo1: @cryofluid-mixer at (1, 5)

    # Vault (3x3) at x=3..5, y=5..7 (center 4, 6)
    vault1: @vault at (4, 6)

    # Unfiltered unloaders feeding T2, T3, and Cryofluid Mixer
    @unloader at (3, 4)
    @unloader at (5, 4)
    @unloader at (3, 6)

    # Message & Logic Processor
    msg1: @message at (8, 6)
    proc1: @logic-processor at (7, 6)
        links vault1 msg1
        mlog = """
        getlink vault 0
        getlink msg 1

        op mul flag @thisy 1000
        op add flag flag @thisx
        op add flag flag 1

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
            print "Mod A: need @zenith"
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
