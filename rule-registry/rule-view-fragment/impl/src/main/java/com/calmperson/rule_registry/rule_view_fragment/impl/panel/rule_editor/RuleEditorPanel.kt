package com.calmperson.rule_registry.rule_view_fragment.impl.panel.rule_editor

import android.content.Context
import android.text.Editable
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.core.widget.doAfterTextChanged
import com.calmperson.cellular_engine.rule.compiler.api.RuleToken
import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleEditorBinding

class RuleEditorPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        addTransition(ChangeBounds())
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 200L
    }

    private val binding = RuleEditorBinding.inflate(LayoutInflater.from(context), this)

    val editorText: CharSequence?
        get() = binding.editor.text

    init {
        orientation = VERTICAL
    }

    fun update(
        source: String, selectionStart: Int, selectionEnd: Int,
        tokens: List<RuleToken>, diagnostic: List<RuleDiagnostic>
    ) {
        binding.editor.update(source, selectionStart, selectionEnd, tokens, diagnostic)
        binding.errorLog.update(diagnostic)
    }

    fun doAfterEditorTextChanged(action: (text: Editable?, selectionStart: Int, selectionEnd: Int) -> Unit) {
        val editor = binding.editor
        editor.doAfterTextChanged { text ->
            action.invoke(text, editor.selectionStart, editor.selectionEnd)
        }
    }

    fun setOnEditorSelectionChangeListener(listener: (selectionStart: Int, selectionEnd: Int) -> Unit) {
        binding.editor.setOnSelectionChangedListener(listener)
    }

    fun showErrorLog() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.errorLog.visibility = VISIBLE
    }

    fun hideErrorLog() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.errorLog.visibility = GONE
    }

    fun insertTextAtCursor(text: String) {
        binding.editor.insertTextAtCursor(text)
    }

}