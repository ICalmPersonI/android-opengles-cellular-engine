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
import com.calmperson.cellular_engine.rule.api.node.validator.RuleNodeValidationResult
import com.calmperson.cellular_engine.rule.api.node.RuleNodeExpressionSpec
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
        RuleNodeExpressionSpec.Operator.Arithmetic::class.sealedSubclasses
            .map { it.objectInstance!! }.sortedBy { operator ->
                when (operator) {
                    is RuleNodeExpressionSpec.Operator.Arithmetic.Plus -> 0
                    is RuleNodeExpressionSpec.Operator.Arithmetic.Minus -> 1
                    is RuleNodeExpressionSpec.Operator.Arithmetic.Multiply -> 2
                    is RuleNodeExpressionSpec.Operator.Arithmetic.Divide -> 3
                    is RuleNodeExpressionSpec.Operator.Arithmetic.Modulo -> 4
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
                            RuleNodeExpressionSpec.Operator.Arithmetic.Plus -> context.getString(R.string.plus_description)
                            RuleNodeExpressionSpec.Operator.Arithmetic.Minus -> context.getString(R.string.minus_description)
                            RuleNodeExpressionSpec.Operator.Arithmetic.Multiply -> context.getString(R.string.multiply_description)
                            RuleNodeExpressionSpec.Operator.Arithmetic.Divide -> context.getString(R.string.divide_description)
                            RuleNodeExpressionSpec.Operator.Arithmetic.Modulo -> context.getString(R.string.modulo_description)
                        }
                    )
                )
            }
        binding.arithmetic.text = arithmeticOperators

        val comparisonOperators = SpannableStringBuilder()
        RuleNodeExpressionSpec.Operator.Comparison::class.sealedSubclasses
            .map { it.objectInstance!! }
            .sortedBy { operator ->
                when (operator) {
                    RuleNodeExpressionSpec.Operator.Comparison.Equal -> 0
                    RuleNodeExpressionSpec.Operator.Comparison.NotEqual -> 1
                    RuleNodeExpressionSpec.Operator.Comparison.Greater -> 2
                    RuleNodeExpressionSpec.Operator.Comparison.GreaterEqual -> 3
                    RuleNodeExpressionSpec.Operator.Comparison.Less -> 4
                    RuleNodeExpressionSpec.Operator.Comparison.LessEqual -> 5
                }
            }.forEachIndexed { index, operator ->
                if (index > 0) {
                    comparisonOperators.append('\n')
                }

                comparisonOperators.append(
                    expressionReferenceBuilder.buildOperator(
                        name = operator.name,
                        description = when (operator) {
                            RuleNodeExpressionSpec.Operator.Comparison.Equal -> context.getString(R.string.equal_description)
                            RuleNodeExpressionSpec.Operator.Comparison.NotEqual -> context.getString(R.string.not_equal_description)
                            RuleNodeExpressionSpec.Operator.Comparison.Greater -> context.getString(R.string.greater_description)
                            RuleNodeExpressionSpec.Operator.Comparison.GreaterEqual -> context.getString(R.string.greater_equal_description)
                            RuleNodeExpressionSpec.Operator.Comparison.Less -> context.getString(R.string.less_description)
                            RuleNodeExpressionSpec.Operator.Comparison.LessEqual -> context.getString(R.string.less_equal_description)
                        }
                    )
                )
            }
        binding.comparison.text = comparisonOperators

        val logicalOperators = SpannableStringBuilder()
        RuleNodeExpressionSpec.Operator.Logical::class.sealedSubclasses
            .map { it.objectInstance!! }
            .sortedBy { operator ->
                when (operator) {
                    RuleNodeExpressionSpec.Operator.Logical.LogicalAnd -> 0
                    RuleNodeExpressionSpec.Operator.Logical.LogicalOr -> 1
                }
            }.forEachIndexed { index, operator ->
                if (index > 0) {
                    logicalOperators.append('\n')
                }

                logicalOperators.append(
                    expressionReferenceBuilder.buildOperator(
                        name = operator.name,
                        description = when (operator) {
                            RuleNodeExpressionSpec.Operator.Logical.LogicalAnd -> context.getString(R.string.logical_and_description)
                            RuleNodeExpressionSpec.Operator.Logical.LogicalOr -> context.getString(R.string.logical_or_description)
                        }
                    )
                )
            }
        binding.logical.text = logicalOperators

        val bitwiseOperators = SpannableStringBuilder()
        RuleNodeExpressionSpec.Operator.Bitwise::class.sealedSubclasses
            .map { it.objectInstance!! }
            .sortedBy { operator ->
                when (operator) {
                    RuleNodeExpressionSpec.Operator.Bitwise.And -> 0
                    RuleNodeExpressionSpec.Operator.Bitwise.Or -> 1
                    RuleNodeExpressionSpec.Operator.Bitwise.Xor -> 2
                    RuleNodeExpressionSpec.Operator.Bitwise.ShiftLeft -> 3
                    RuleNodeExpressionSpec.Operator.Bitwise.ShiftRight -> 4
                    RuleNodeExpressionSpec.Operator.Bitwise.BitwiseNot -> 5
                }
            }.forEachIndexed { index, operator ->
                if (index > 0) {
                    bitwiseOperators.append('\n')
                }

                bitwiseOperators.append(
                    expressionReferenceBuilder.buildOperator(
                        name = operator.name,
                        description = when (operator) {
                            RuleNodeExpressionSpec.Operator.Bitwise.And -> context.getString(R.string.and_description)
                            RuleNodeExpressionSpec.Operator.Bitwise.Or -> context.getString(R.string.or_description)
                            RuleNodeExpressionSpec.Operator.Bitwise.Xor -> context.getString(R.string.xor_description)
                            RuleNodeExpressionSpec.Operator.Bitwise.ShiftLeft -> context.getString(R.string.shift_left_description)
                            RuleNodeExpressionSpec.Operator.Bitwise.ShiftRight -> context.getString(R.string.shift_right_description)
                            RuleNodeExpressionSpec.Operator.Bitwise.BitwiseNot -> context.getString(R.string.bitwise_not_description)
                        }
                    )
                )
            }
        binding.bitwise.text = bitwiseOperators

        val constants = SpannableStringBuilder()
        RuleNodeExpressionSpec.Constant::class.sealedSubclasses
            .map { it.objectInstance!! }
            .sortedBy { constant ->
                when (constant) {
                    RuleNodeExpressionSpec.Constant.Acc -> 0
                    RuleNodeExpressionSpec.Constant.Nw -> 1
                    RuleNodeExpressionSpec.Constant.N -> 2
                    RuleNodeExpressionSpec.Constant.Ne -> 3
                    RuleNodeExpressionSpec.Constant.W -> 4
                    RuleNodeExpressionSpec.Constant.Self -> 5
                    RuleNodeExpressionSpec.Constant.E -> 6
                    RuleNodeExpressionSpec.Constant.Sw -> 7
                    RuleNodeExpressionSpec.Constant.S -> 8
                    RuleNodeExpressionSpec.Constant.Se -> 9
                }
            }.forEachIndexed { index, constant ->
                if (index > 0) {
                    constants.append('\n')
                }

                constants.append(
                    expressionReferenceBuilder.buildConstant(
                        name = constant.name,
                        description = when (constant) {
                            RuleNodeExpressionSpec.Constant.Acc -> context.getString(R.string.acc_description)
                            RuleNodeExpressionSpec.Constant.Nw -> context.getString(R.string.nw_description)
                            RuleNodeExpressionSpec.Constant.N -> context.getString(R.string.n_description)
                            RuleNodeExpressionSpec.Constant.Ne -> context.getString(R.string.ne_description)
                            RuleNodeExpressionSpec.Constant.W -> context.getString(R.string.w_description)
                            RuleNodeExpressionSpec.Constant.Self -> context.getString(R.string.self_description)
                            RuleNodeExpressionSpec.Constant.E -> context.getString(R.string.e_description)
                            RuleNodeExpressionSpec.Constant.Sw -> context.getString(R.string.sw_description)
                            RuleNodeExpressionSpec.Constant.S -> context.getString(R.string.s_description)
                            RuleNodeExpressionSpec.Constant.Se -> context.getString(R.string.se_description)
                        }
                    )
                )
            }
        binding.constants.text = constants

        val functions = SpannableStringBuilder()
        RuleNodeExpressionSpec.Function::class.sealedSubclasses
            .map { it.objectInstance!! }
            .sortedBy { function ->
                when (function) {
                    RuleNodeExpressionSpec.Function.CountMoore -> 0
                    RuleNodeExpressionSpec.Function.CountMooreLsb -> 1
                    RuleNodeExpressionSpec.Function.CountVonNeumann -> 2
                    RuleNodeExpressionSpec.Function.CountVonNeumannLsb -> 3
                    RuleNodeExpressionSpec.Function.SumMoore -> 4
                    RuleNodeExpressionSpec.Function.SumVonNeumann -> 5
                }
            }.forEachIndexed { index, function ->
                if (index > 0) {
                    functions.append('\n')
                }
                functions.append(
                    expressionReferenceBuilder.buildFunction(
                        name = function.name,
                        description = when (function) {
                            RuleNodeExpressionSpec.Function.CountMoore -> context.getString(R.string.cm_description)
                            RuleNodeExpressionSpec.Function.CountMooreLsb -> context.getString(R.string.cml_description)
                            RuleNodeExpressionSpec.Function.CountVonNeumann -> context.getString(R.string.cvn_description)
                            RuleNodeExpressionSpec.Function.CountVonNeumannLsb -> context.getString(R.string.cvnl_description)
                            RuleNodeExpressionSpec.Function.SumMoore -> context.getString(R.string.sm_description)
                            RuleNodeExpressionSpec.Function.SumVonNeumann -> context.getString(R.string.svn_description)
                        },
                        arguments = function.args.map { arg ->
                            ExpressionReferenceBuilder.Argument(
                                name = arg.name,
                                description = when (arg) {
                                    RuleNodeExpressionSpec.Function.Arg.Target -> context.getString(R.string.target_arg_description)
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