package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.rule_node_context

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.view.marginBottom
import androidx.core.view.marginTop
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import com.calmperson.cellular_engine.rule.api.node.RuleNodeValidationResult
import com.calmperson.cellular_engine.rule.api.shader.RuleShaderSpec
import com.calmperson.resources.R
import com.calmperson.resources.no_filter_array_adapter.NoFilterArrayAdapter
import com.calmperson.rule_registry.rule_view_fragment.impl.RuleViewFragmentViewModel
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleNodeContextDialogBinding
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.rule_node_context.RuleNodeContextDialogViewModel.Companion.ACTION_NODE_OPERATIONS
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlin.uuid.ExperimentalUuidApi

class RuleNodeContextDialog : BottomSheetDialogFragment() {

    companion object {
        val TAG = RuleNodeContextDialog::class.simpleName
    }

    private val expressionErrorFormatter: ExpressionErrorFormatter by lazy {
        ExpressionErrorFormatter(requireContext())
    }

    private val expressionReferenceBuilder: ExpressionReferenceBuilder by lazy {
        ExpressionReferenceBuilder(requireContext())
    }

    var onDismissCallback: (() -> Unit)? = null

    private val viewmodel: RuleNodeContextDialogViewModel by viewModels({ requireParentFragment() })
    private val parentViewmodel: RuleViewFragmentViewModel by viewModels({ requireParentFragment() })

    private var _binding: RuleNodeContextDialogBinding? = null
    private val binding: RuleNodeContextDialogBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            dismissAllowingStateLoss()
        }
    }

    override fun onStart() {
        super.onStart()

        fun View.totalHeight(): Int = height + marginTop + marginBottom

        val dialog = dialog as? BottomSheetDialog ?: return
        val bottomSheet =
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                ?: return
        val behavior = BottomSheetBehavior.from(bottomSheet)

        binding.peekPanel.post {
            val desiredPeekHeight =
                binding.dragHandle.totalHeight() + binding.peekPanel.totalHeight()

            behavior.peekHeight = desiredPeekHeight

            behavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = RuleNodeContextDialogBinding.inflate(inflater, container, false)

        val nodeId = viewmodel.nodeId.value ?: throw IllegalStateException()
        val type = viewmodel.nodeType.value ?: throw IllegalStateException()

        val validationResult = parentViewmodel.getNodeValidationResult(nodeId)
        val expression = parentViewmodel.getNodeExpression(nodeId)

        if (validationResult is RuleNodeValidationResult.Invalid.Expression) {
            binding.expressionError.text =
                expressionErrorFormatter.format(expression, validationResult.errors)
            binding.expressionErrorContainer.visibility = View.VISIBLE

            binding.expressionInputLayout.error =
                requireContext().getString(R.string.swip_up_for_error_details)
        } else {
            binding.expressionErrorContainer.visibility = View.GONE
            binding.expressionInputLayout.error = null
        }

        when (type) {
            RuleNodeType.Action -> {
                binding.actionNodeOperationSelectorLabel.visibility = View.VISIBLE
                binding.actionNodeOperationSelector.visibility = View.VISIBLE
                binding.expressionInputLayoutLabel.text = requireContext().getString(R.string.expression)
            }

            RuleNodeType.Condition -> {
                binding.actionNodeOperationSelectorLabel.visibility = View.GONE
                binding.actionNodeOperationSelector.visibility = View.GONE
                binding.expressionInputLayoutLabel.text = requireContext().getString(R.string.condition)
            }

            RuleNodeType.Set -> {
                binding.actionNodeOperationSelectorLabel.visibility = View.GONE
                binding.actionNodeOperationSelector.visibility = View.GONE
                binding.expressionInputLayoutLabel.text = requireContext().getString(R.string.expression)
            }

        }

        setupExpressionReferenceContainer()

        setupExpressionTextInputLayout()
        setupActionNodeOperationSelector()

        observeExpression()
        observeActionNodeOpItem()

        return binding.root
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog

        dialog.window?.apply {
            clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }

        return dialog
    }


    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)

        @OptIn(ExperimentalUuidApi::class)
        parentViewmodel.replace(
            targetId = viewmodel.nodeId.value ?: throw IllegalStateException(),
            nodeType = viewmodel.nodeType.value ?: throw IllegalStateException(),
            expression = viewmodel.expression.value,
            op = viewmodel.actionNodeOpItem.value?.value
        )

        onDismissCallback?.invoke()
        onDismissCallback = null
    }

    override fun onDestroyView()  {
        super.onDestroyView()
        _binding = null
    }

    private fun setupExpressionTextInputLayout() {
        binding.expressionTextInputEditText.doOnTextChanged { expression, _, _, _ ->
            viewmodel.setExpression(expression.toString())
        }
    }

    private fun setupActionNodeOperationSelector() {
        binding.actionNodeOperationAutoCompleteTextView.setOnItemClickListener { parent, _, position, _ ->
            val item = parent.adapter.getItem(position) as ActionNodeOperationSelectorItem
            viewmodel.setActionNodeOp(item.value)
            binding.actionNodeOperationAutoCompleteTextView.setText(
                item.text.asString(
                    requireContext()
                )
            )
        }

        val adapter = NoFilterArrayAdapter(
            requireContext(),
            R.layout.drop_down_menu_item,
            ACTION_NODE_OPERATIONS
        )
        binding.actionNodeOperationAutoCompleteTextView.setAdapter(adapter)
    }

    private fun setupExpressionReferenceContainer() {
        val context = requireContext()

        val arithmeticOperators = SpannableStringBuilder()
        RuleShaderSpec.Operator.Arithmetic::class.sealedSubclasses
            .map { it.objectInstance!! }.sortedBy { operator ->
                when (operator) {
                    is RuleShaderSpec.Operator.Arithmetic.Plus -> 0
                    is RuleShaderSpec.Operator.Arithmetic.Minus -> 1
                    is RuleShaderSpec.Operator.Arithmetic.Multiply -> 2
                    is RuleShaderSpec.Operator.Arithmetic.Divide -> 3
                    is RuleShaderSpec.Operator.Arithmetic.Modulo -> 4
                }
            }
            .forEachIndexed { index, operator ->
                if (index > 0) {
                    arithmeticOperators.append('\n')
                }

                arithmeticOperators.append(
                    expressionReferenceBuilder.buildOperator(
                        name = operator.name,
                        description = when (operator) {
                            RuleShaderSpec.Operator.Arithmetic.Plus -> context.getString(R.string.plus_description)
                            RuleShaderSpec.Operator.Arithmetic.Minus -> context.getString(R.string.minus_description)
                            RuleShaderSpec.Operator.Arithmetic.Multiply -> context.getString(R.string.multiply_description)
                            RuleShaderSpec.Operator.Arithmetic.Divide -> context.getString(R.string.divide_description)
                            RuleShaderSpec.Operator.Arithmetic.Modulo -> context.getString(R.string.modulo_description)
                        }
                    )
                )
            }
        binding.arithmetic.text = arithmeticOperators

        val comparisonOperators = SpannableStringBuilder()
        RuleShaderSpec.Operator.Comparison::class.sealedSubclasses
            .map { it.objectInstance!! }
            .sortedBy { operator ->
                when (operator) {
                    RuleShaderSpec.Operator.Comparison.Equal -> 0
                    RuleShaderSpec.Operator.Comparison.NotEqual -> 1
                    RuleShaderSpec.Operator.Comparison.Greater -> 2
                    RuleShaderSpec.Operator.Comparison.GreaterEqual -> 3
                    RuleShaderSpec.Operator.Comparison.Less -> 4
                    RuleShaderSpec.Operator.Comparison.LessEqual -> 5
                }
            }.forEachIndexed { index, operator ->
                if (index > 0) {
                    comparisonOperators.append('\n')
                }

                comparisonOperators.append(
                    expressionReferenceBuilder.buildOperator(
                        name = operator.name,
                        description = when (operator) {
                            RuleShaderSpec.Operator.Comparison.Equal -> context.getString(R.string.equal_description)
                            RuleShaderSpec.Operator.Comparison.NotEqual -> context.getString(R.string.not_equal_description)
                            RuleShaderSpec.Operator.Comparison.Greater -> context.getString(R.string.greater_description)
                            RuleShaderSpec.Operator.Comparison.GreaterEqual -> context.getString(R.string.greater_equal_description)
                            RuleShaderSpec.Operator.Comparison.Less -> context.getString(R.string.less_description)
                            RuleShaderSpec.Operator.Comparison.LessEqual -> context.getString(R.string.less_equal_description)
                        }
                    )
                )
            }
        binding.comparison.text = comparisonOperators

        val logicalOperators = SpannableStringBuilder()
        RuleShaderSpec.Operator.Logical::class.sealedSubclasses
            .map { it.objectInstance!! }
            .sortedBy { operator ->
                when (operator) {
                    RuleShaderSpec.Operator.Logical.LogicalAnd -> 0
                    RuleShaderSpec.Operator.Logical.LogicalOr -> 1
                }
            }.forEachIndexed { index, operator ->
                if (index > 0) {
                    logicalOperators.append('\n')
                }

                logicalOperators.append(
                    expressionReferenceBuilder.buildOperator(
                        name = operator.name,
                        description = when (operator) {
                            RuleShaderSpec.Operator.Logical.LogicalAnd -> context.getString(R.string.logical_and_description)
                            RuleShaderSpec.Operator.Logical.LogicalOr -> context.getString(R.string.logical_or_description)
                        }
                    )
                )
            }
        binding.logical.text = logicalOperators

        val bitwiseOperators = SpannableStringBuilder()
        RuleShaderSpec.Operator.Bitwise::class.sealedSubclasses
            .map { it.objectInstance!! }
            .sortedBy { operator ->
                when (operator) {
                    RuleShaderSpec.Operator.Bitwise.And -> 0
                    RuleShaderSpec.Operator.Bitwise.Or -> 1
                    RuleShaderSpec.Operator.Bitwise.Xor -> 2
                    RuleShaderSpec.Operator.Bitwise.ShiftLeft -> 3
                    RuleShaderSpec.Operator.Bitwise.ShiftRight -> 4
                    RuleShaderSpec.Operator.Bitwise.BitwiseNot -> 5
                }
            }.forEachIndexed { index, operator ->
                if (index > 0) {
                    bitwiseOperators.append('\n')
                }

                bitwiseOperators.append(
                    expressionReferenceBuilder.buildOperator(
                        name = operator.name,
                        description = when (operator) {
                            RuleShaderSpec.Operator.Bitwise.And -> context.getString(R.string.and_description)
                            RuleShaderSpec.Operator.Bitwise.Or -> context.getString(R.string.or_description)
                            RuleShaderSpec.Operator.Bitwise.Xor -> context.getString(R.string.xor_description)
                            RuleShaderSpec.Operator.Bitwise.ShiftLeft -> context.getString(R.string.shift_left_description)
                            RuleShaderSpec.Operator.Bitwise.ShiftRight -> context.getString(R.string.shift_right_description)
                            RuleShaderSpec.Operator.Bitwise.BitwiseNot -> context.getString(R.string.bitwise_not_description)
                        }
                    )
                )
            }
        binding.bitwise.text = bitwiseOperators

        val constants = SpannableStringBuilder()
        RuleShaderSpec.Constant::class.sealedSubclasses
            .map { it.objectInstance!! }
            .sortedBy { constant ->
                when (constant) {
                    RuleShaderSpec.Constant.Acc -> 0
                    RuleShaderSpec.Constant.Nw -> 1
                    RuleShaderSpec.Constant.N -> 2
                    RuleShaderSpec.Constant.Ne -> 3
                    RuleShaderSpec.Constant.W -> 4
                    RuleShaderSpec.Constant.Self -> 5
                    RuleShaderSpec.Constant.E -> 6
                    RuleShaderSpec.Constant.Sw -> 7
                    RuleShaderSpec.Constant.S -> 8
                    RuleShaderSpec.Constant.Se -> 9
                }
            }.forEachIndexed { index, constant ->
                if (index > 0) {
                    constants.append('\n')
                }

                constants.append(
                    expressionReferenceBuilder.buildConstant(
                        name = constant.name,
                        description = when (constant) {
                            RuleShaderSpec.Constant.Acc -> context.getString(R.string.acc_description)
                            RuleShaderSpec.Constant.Nw -> context.getString(R.string.nw_description)
                            RuleShaderSpec.Constant.N -> context.getString(R.string.n_description)
                            RuleShaderSpec.Constant.Ne -> context.getString(R.string.ne_description)
                            RuleShaderSpec.Constant.W -> context.getString(R.string.w_description)
                            RuleShaderSpec.Constant.Self -> context.getString(R.string.self_description)
                            RuleShaderSpec.Constant.E -> context.getString(R.string.e_description)
                            RuleShaderSpec.Constant.Sw -> context.getString(R.string.sw_description)
                            RuleShaderSpec.Constant.S -> context.getString(R.string.s_description)
                            RuleShaderSpec.Constant.Se -> context.getString(R.string.se_description)
                        }
                    )
                )
            }
        binding.constants.text = constants

        val functions = SpannableStringBuilder()
        RuleShaderSpec.Function::class.sealedSubclasses
            .map { it.objectInstance!! }
            .sortedBy { function ->
                when (function) {
                    RuleShaderSpec.Function.CountMoore -> 0
                    RuleShaderSpec.Function.CountMooreLsb -> 1
                    RuleShaderSpec.Function.CountVonNeumann -> 2
                    RuleShaderSpec.Function.CountVonNeumannLsb -> 3
                    RuleShaderSpec.Function.SumMoore -> 4
                    RuleShaderSpec.Function.SumVonNeumann -> 5
                }
            }.forEachIndexed { index, function ->
                if (index > 0) {
                    functions.append('\n')
                }
                functions.append(
                    expressionReferenceBuilder.buildFunction(
                        name = function.name,
                        description = when (function) {
                            RuleShaderSpec.Function.CountMoore -> context.getString(R.string.cm_description)
                            RuleShaderSpec.Function.CountMooreLsb -> context.getString(R.string.cml_description)
                            RuleShaderSpec.Function.CountVonNeumann -> context.getString(R.string.cvn_description)
                            RuleShaderSpec.Function.CountVonNeumannLsb -> context.getString(R.string.cvnl_description)
                            RuleShaderSpec.Function.SumMoore -> context.getString(R.string.sm_description)
                            RuleShaderSpec.Function.SumVonNeumann -> context.getString(R.string.svn_description)
                        },
                        arguments = function.args.map { arg ->
                            ExpressionReferenceBuilder.Argument(
                                name = arg.name,
                                description = when (arg) {
                                    RuleShaderSpec.Function.Arg.Target -> context.getString(R.string.target_arg_description)
                                }
                            )
                        }
                    )
                )
            }
        binding.functions.text = functions
    }

    private fun observeExpression() {
        viewmodel.expression
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { expression ->
                val fieldValue = binding.expressionTextInputEditText.text.toString()
                if (expression == fieldValue) return@onEach
                binding.expressionTextInputEditText.setText(expression)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeActionNodeOpItem() {
        viewmodel.actionNodeOpItem
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull()
            .map { item -> item.text.asString(requireContext()) }
            .onEach { text ->
                if (binding.actionNodeOperationAutoCompleteTextView.text.toString() == text) return@onEach
                binding.actionNodeOperationAutoCompleteTextView.setText(text)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }


}