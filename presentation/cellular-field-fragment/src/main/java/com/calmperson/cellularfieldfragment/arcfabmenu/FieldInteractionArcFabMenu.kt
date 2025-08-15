package com.calmperson.cellularfieldfragment.arcfabmenu

import com.calmperson.arcfabmenu.ArcFabMenu
import com.calmperson.arcfabmenu.ButtonConfig
import com.calmperson.cellularfieldfragment.CellularFieldFragment
import com.calmperson.cellularfieldfragment.CellularFieldFragmentViewModel
import com.calmperson.cellularfieldfragment.FieldMode
import com.calmperson.cellularfieldfragment.R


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

    val clearModeButton = ButtonConfig(
        iconId = R.drawable.eraser,
        onClick = {
            viewModel.fieldMode = FieldMode.CLEAR
            arcFabMenu.setRootButtonIcon(R.drawable.eraser)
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
            listOf(moveModeButton, drawModeButton, clearModeButton)
        )
    }

}
