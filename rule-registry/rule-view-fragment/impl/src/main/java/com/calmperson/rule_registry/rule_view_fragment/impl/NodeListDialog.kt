package com.calmperson.rule_registry.rule_view_fragment.impl

import android.os.Bundle
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.rule.RuleNode
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.NodeListDialogBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.listitem.ListItemCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textview.MaterialTextView
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.lang.IllegalStateException

class NodeListDialog : BottomSheetDialogFragment() {

    companion object {
        val TAG = NodeListDialog::class.simpleName!!
    }

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        addTransition(ChangeBounds())
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 150L
    }

    private val viewmodel by viewModels<NodeListDialogViewModel>()

    private var _binding: NodeListDialogBinding? = null
    private val binding: NodeListDialogBinding
        get() = _binding ?: throw IllegalStateException()

    private val lookup = hashMapOf<String, View>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        lookup.clear()
        _binding = NodeListDialogBinding.inflate(inflater, container, false)

        RuleNode.Condition::class.sealedSubclasses.forEach { `class` ->
            val name = `class`.simpleName!!
            val item = inflater.inflate(R.layout.node_list_dialog_item, container)
            val card = item.findViewById<ListItemCardView>(R.id.card)
            val label = card.findViewById<MaterialTextView>(R.id.label)
            val layout = item.findViewById<TextInputLayout>(R.id.text_input_layout)
            val editText = layout.findViewById<TextInputEditText>(R.id.text_input_edit_text)
            layout.hint = name
            label.text = name
            editText.doOnTextChanged { text, _, _, _ ->
                viewmodel.cache[name] = text.toString()
            }
            binding.conditionNodeList.addView(item)
            card.setOnClickListener {
                viewmodel.selectNode(name)
            }
            lookup[name] = item
        }

        RuleNode.Action::class.sealedSubclasses.forEach { `class` ->
            val name = `class`.simpleName!!
            val item = inflater.inflate(R.layout.node_list_dialog_item, container)
            val card = item.findViewById<ListItemCardView>(R.id.card)
            val label = card.findViewById<MaterialTextView>(R.id.label)
            val layout = item.findViewById<TextInputLayout>(R.id.text_input_layout)
            val editText = layout.findViewById<TextInputEditText>(R.id.text_input_edit_text)
            layout.hint = name
            label.text = name
            editText.doOnTextChanged { text, _, _, _ ->
                viewmodel.cache[name] = text.toString()
            }
            binding.actionNodeList.addView(item)
            card.setOnClickListener {
                viewmodel.selectNode(name)
            }
            lookup[name] = item
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.selectedNode.onEach {
                    TransitionManager.beginDelayedTransition(binding.root, transitionSet)

                    lookup.values.forEach { item ->
                        val card = item.findViewById<ListItemCardView>(R.id.card)
                        val label = card.findViewById<MaterialTextView>(R.id.label)
                        val layout = item.findViewById<TextInputLayout>(R.id.text_input_layout)
                        val confirmButton = card.findViewById<MaterialButton>(R.id.confirm_button)
                        card.isChecked = false
                        label.visibility = View.VISIBLE
                        layout.visibility = View.GONE
                        confirmButton.visibility = View.GONE
                    }
                }.filterNotNull().onEach { id ->
                    TransitionManager.beginDelayedTransition(binding.root, transitionSet)

                    val item = lookup.getValue(id)
                    val card = item.findViewById<ListItemCardView>(R.id.card)
                    val label = card.findViewById<MaterialTextView>(R.id.label)
                    val layout = item.findViewById<TextInputLayout>(R.id.text_input_layout)
                    val confirmButton = card.findViewById<MaterialButton>(R.id.confirm_button)
                    card.isChecked = true
                    label.visibility = View.GONE
                    layout.visibility = View.VISIBLE
                    confirmButton.visibility = View.VISIBLE
                }.launchIn(this)
            }
        }

        return binding.root
    }

    override fun onDestroy() {
        super.onDestroy()
        lookup.clear()
        _binding = null
    }
}