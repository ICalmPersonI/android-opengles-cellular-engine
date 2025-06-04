package com.calmperson.presentation.cellularfield.arcfabmenu

import com.calmperson.arcfabmenu.ArcFabMenu
import com.calmperson.arcfabmenu.ButtonConfig
import com.calmperson.presentation.R
import com.calmperson.presentation.cellularfield.CellularFieldFragment
import com.calmperson.presentation.cellularfield.CellularFieldFragmentViewModel
import com.calmperson.presentation.cellularfield.FieldMode

class FieldInteractionArcFabMenu(
    fragment: CellularFieldFragment,
    arcFabMenu: ArcFabMenu,
    viewModel: CellularFieldFragmentViewModel
) {

    val moveModeButton = ButtonConfig(
        iconId = R.drawable.move,
        onClick = {
            viewModel.fieldMode = FieldMode.MOVE
            arcFabMenu.setRootButtonIcon(R.drawable.move)
            arcFabMenu.close()
        }
    )

    val drawModeButton = ButtonConfig(
        iconId = R.drawable.pencil,
        onClick = {
            viewModel.fieldMode = FieldMode.DRAW
            arcFabMenu.setRootButtonIcon(R.drawable.pencil)
            arcFabMenu.close()
        }
    )

    init {
        if (viewModel.fieldMode == FieldMode.MOVE) {
            arcFabMenu.setRootButtonIcon(R.drawable.move)
        } else {
            arcFabMenu.setRootButtonIcon(R.drawable.pencil)
        }

        arcFabMenu.setButtons(
            listOf(moveModeButton, drawModeButton)
        )
    }

}