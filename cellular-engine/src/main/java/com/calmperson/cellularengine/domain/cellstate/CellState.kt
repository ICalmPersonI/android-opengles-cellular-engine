package com.calmperson.cellularengine.domain.cellstate

import com.badlogic.gdx.graphics.Color
import it.unimi.dsi.fastutil.objects.ObjectArrayList

public class CellState(
    public val id: Byte,
    public val color: Color,
    public val transitions: ObjectArrayList<CellStateTransition>,
)