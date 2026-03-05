package com.calmperson.cellular_field_fragment.arc_fab_menu

import com.calmperson.arc_fab_menu.ArcFabMenu
import com.calmperson.arc_fab_menu.ButtonConfig
import com.calmperson.cellular_field_fragment.CellularFieldFragment
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.FieldMode
import com.calmperson.cellular_field_fragment.R


class FieldInteractionArcFabMenu(
    fragment: CellularFieldFragment,
    arcFabMenu: ArcFabMenu,
    viewModel: CellularFieldFragmentViewModel
) {

    val moveModeButton: ButtonConfig = ButtonConfig(
        iconId = R.drawable.move,
        onClick = {
            viewModel.fieldMode = FieldMode.MOVE
            arcFabMenu.setRootButtonIcon(R.drawable.move)
            arcFabMenu.close()
        }
    )

    val drawModeButton: ButtonConfig = ButtonConfig(
        iconId = R.drawable.pencil,
        onClick = {
            viewModel.fieldMode = FieldMode.DRAW
            arcFabMenu.setRootButtonIcon(R.drawable.pencil)
            arcFabMenu.close()
        }
    )

    val clearModeButton: ButtonConfig = ButtonConfig(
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
