package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.rule_node_context

import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.resources.Text
import com.calmperson.resources.no_filter_array_adapter.NoFilterArrayAdapterItem

class ActionNodeOperationSelectorItem(
    val value: ActionOp,
    override val text: Text
) : NoFilterArrayAdapterItem
