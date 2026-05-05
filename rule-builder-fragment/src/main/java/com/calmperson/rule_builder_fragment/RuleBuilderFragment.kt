package com.calmperson.rule_builder_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.calmperson.rule.RuleBuilder
import com.calmperson.rule_builder_fragment.databinding.RuleBuilderFragmentBinding

class RuleBuilderFragment : Fragment() {


    private var binding: RuleBuilderFragmentBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = RuleBuilderFragmentBinding.inflate(inflater, container, false)

        /*
        binding?.ruleTreeView?.update(
            rule = RuleBuilder.withSelf().and(1).isEquals(
                arg = 1,
                thenBranch = RuleBuilder.countNeighbors().isIn(
                    array = byteArrayOf(2, 3),
                    thenBranch = RuleBuilder.returns(1),
                    elseBranch = RuleBuilder.returns(0)
                ),
                elseBranch = RuleBuilder.withSelf().and(1).isEquals(
                    arg = 0,
                    thenBranch = RuleBuilder.countNeighbors().isEquals(
                        arg = 3,
                        thenBranch = RuleBuilder.returns(1),
                        elseBranch = RuleBuilder.returns(0)
                    ),
                    elseBranch = RuleBuilder.returns(0)
                )
            ).build(name = "GameOfLife")
        )

         */

        binding?.ruleTreeView?.update(
            rule = RuleBuilder.countNeighbors().plusSelf().isIn(
                array = byteArrayOf(0, 1, 2, 3, 5),
                thenBranch = RuleBuilder.withSelf().shl(1).or(0),
                elseBranch = RuleBuilder.countNeighbors().plusSelf().isIn(
                    array = byteArrayOf(4, 6, 7, 8, 9),
                    thenBranch = RuleBuilder.withSelf().shl(1).or(1),
                    elseBranch = RuleBuilder.returns(1)
                )
            ).build(name = "Vote")
        )

        return binding?.root
    }
}