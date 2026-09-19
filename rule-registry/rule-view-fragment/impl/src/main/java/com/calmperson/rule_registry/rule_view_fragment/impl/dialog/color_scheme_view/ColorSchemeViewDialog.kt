package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.color_scheme_view

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.marginBottom
import androidx.core.view.marginTop
import androidx.fragment.app.viewModels
import com.calmperson.rule_registry.rule_view_fragment.impl.RuleViewFragmentViewModel
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.ColorSchemeViewBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ColorSchemeViewDialog : BottomSheetDialogFragment() {

    companion object {
        val TAG = ColorSchemeViewDialog::class.simpleName
    }

    private val viewmodel: RuleViewFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private var _binding: ColorSchemeViewBinding? = null
    private val binding: ColorSchemeViewBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onStart() {
        super.onStart()

        fun View.totalHeight(): Int = height + marginTop + marginBottom

        val dialog = dialog as? BottomSheetDialog ?: return
        val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) ?: return
        val behavior = BottomSheetBehavior.from(bottomSheet)

        val contentHeight = binding.root.height
        val parentHeight = (bottomSheet.parent as? View)?.height ?: 0

        binding.root.post {
            if (contentHeight > 0 && parentHeight > 0) {
                if (contentHeight <= parentHeight) {
                    behavior.state = BottomSheetBehavior.STATE_EXPANDED
                } else {
                    behavior.peekHeight = binding.colorSchemeViewLabel.totalHeight()
                    behavior.state = BottomSheetBehavior.STATE_COLLAPSED
                }
            }
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ColorSchemeViewBinding.inflate(inflater, container, false)
        viewmodel.createColorScheme()?.let { scheme ->
            binding.colorSchemeView.update(scheme.getAsArgb())
        } ?: throw IllegalStateException()
        return binding.root
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
    }

}