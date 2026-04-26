import android.graphics.Color
import com.calmperson.rule_builder_fragment.ElseRoot
import com.calmperson.rule_builder_fragment.RuleTreeConditionNode
import com.calmperson.rule_builder_fragment.SimpleNode
import com.calmperson.rule_builder_fragment.ThanRoot

object DebugTree {

    val root = SimpleNode(
        text = "Root",
        color = Color.LTGRAY,
        next = RuleTreeConditionNode(
            text = "root_condition",
            color = Color.RED,

            thenBranch = ThanRoot(
                next = SimpleNode(
                    text = "root_then",
                    color = Color.GREEN,
                    next = RuleTreeConditionNode(
                        text = "root_then_cond_A",
                        color = Color.BLUE,

                        thenBranch = ThanRoot(
                            next = SimpleNode(
                                text = "A_then_1",
                                color = Color.CYAN,
                                next = SimpleNode(
                                    text = "A_then_2",
                                    color = Color.CYAN,
                                    next = RuleTreeConditionNode(
                                        text = "A_deep_cond_1",
                                        color = Color.MAGENTA,

                                        thenBranch = ThanRoot(
                                            next = SimpleNode(
                                                text = "A_deep_then_1",
                                                color = Color.GREEN,
                                                next = SimpleNode(
                                                    text = "A_deep_then_tail",
                                                    color = Color.GRAY
                                                )
                                            )
                                        ),

                                        elseBranches = arrayOf(
                                            ElseRoot(
                                                next = SimpleNode(
                                                    text = "A_deep_else_1",
                                                    color = Color.YELLOW,
                                                    next = RuleTreeConditionNode(
                                                        text = "A_deep_else_cond_2",
                                                        color = Color.YELLOW,

                                                        thenBranch = ThanRoot(
                                                            next = SimpleNode(
                                                                text = "A_deep_else_then_2",
                                                                color = Color.GREEN
                                                            )
                                                        ),

                                                        elseBranches = arrayOf(
                                                            ElseRoot(
                                                                next = SimpleNode(
                                                                    text = "A_leaf_1",
                                                                    color = Color.DKGRAY
                                                                )
                                                            )
                                                        )
                                                    )
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        ),

                        elseBranches = arrayOf(
                            ElseRoot(
                                next = SimpleNode(
                                    text = "A_else_1",
                                    color = Color.YELLOW,
                                    next = RuleTreeConditionNode(
                                        text = "A_else_cond_B",
                                        color = Color.BLUE,

                                        thenBranch = ThanRoot(
                                            next = SimpleNode(
                                                text = "B_then_1",
                                                color = Color.CYAN,
                                                next = RuleTreeConditionNode(
                                                    text = "B_then_cond",
                                                    color = Color.BLUE,

                                                    thenBranch = ThanRoot(
                                                        next = SimpleNode(
                                                            text = "B_then_then",
                                                            color = Color.GREEN,
                                                            next = SimpleNode(
                                                                text = "B_leaf_1",
                                                                color = Color.GRAY
                                                            )
                                                        )
                                                    ),

                                                    elseBranches = arrayOf(
                                                        ElseRoot(
                                                            next = SimpleNode(
                                                                text = "B_then_else",
                                                                color = Color.RED,
                                                                next = RuleTreeConditionNode(
                                                                    text = "B_deep_cond",
                                                                    color = Color.MAGENTA,

                                                                    thenBranch = ThanRoot(
                                                                        next = SimpleNode(
                                                                            text = "B_deep_then",
                                                                            color = Color.GREEN
                                                                        )
                                                                    ),

                                                                    elseBranches = arrayOf(
                                                                        ElseRoot(
                                                                            next = SimpleNode(
                                                                                text = "B_leaf_2",
                                                                                color = Color.DKGRAY
                                                                            )
                                                                        )
                                                                    )
                                                                )
                                                            )
                                                        )
                                                    )
                                                )
                                            )
                                        ),

                                        elseBranches = arrayOf(
                                            ElseRoot(
                                                next = SimpleNode(
                                                    text = "B_else_1",
                                                    color = Color.RED,
                                                    next = SimpleNode(
                                                        text = "B_else_chain_1",
                                                        color = Color.CYAN,
                                                        next = SimpleNode(
                                                            text = "B_else_chain_2",
                                                            color = Color.YELLOW,
                                                            next = RuleTreeConditionNode(
                                                                text = "B_chain_cond_final",
                                                                color = Color.BLUE,

                                                                thenBranch = ThanRoot(
                                                                    next = SimpleNode(
                                                                        text = "B_chain_then",
                                                                        color = Color.GREEN,
                                                                        next = SimpleNode(
                                                                            text = "B_leaf_3",
                                                                            color = Color.GRAY
                                                                        )
                                                                    )
                                                                ),

                                                                elseBranches = arrayOf(
                                                                    ElseRoot(
                                                                        next = SimpleNode(
                                                                            text = "B_chain_else",
                                                                            color = Color.RED,
                                                                            next = RuleTreeConditionNode(
                                                                                text = "B_chain_deep_cond",
                                                                                color = Color.MAGENTA,

                                                                                thenBranch = ThanRoot(
                                                                                    next = SimpleNode(
                                                                                        text = "B_chain_deep_then",
                                                                                        color = Color.GREEN
                                                                                    )
                                                                                ),

                                                                                elseBranches = arrayOf(
                                                                                    ElseRoot(
                                                                                        next = SimpleNode(
                                                                                            text = "B_leaf_4",
                                                                                            color = Color.DKGRAY
                                                                                        )
                                                                                    )
                                                                                )
                                                                            )
                                                                        )
                                                                    )
                                                                )
                                                            )
                                                        )
                                                    )
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            ),

            elseBranches = arrayOf(
                ElseRoot(
                    next = SimpleNode(
                        text = "root_else",
                        color = Color.RED,
                        next = RuleTreeConditionNode(
                            text = "root_else_cond_A2",
                            color = Color.BLUE,

                            thenBranch = ThanRoot(
                                next = SimpleNode(
                                    text = "C_then_1",
                                    color = Color.CYAN,
                                    next = RuleTreeConditionNode(
                                        text = "C_then_cond",
                                        color = Color.BLUE,

                                        thenBranch = ThanRoot(
                                            next = SimpleNode(
                                                text = "C_then_then",
                                                color = Color.GREEN,
                                                next = RuleTreeConditionNode(
                                                    text = "C_nested_cond",
                                                    color = Color.MAGENTA,

                                                    thenBranch = ThanRoot(
                                                        next = SimpleNode(
                                                            text = "C_nested_then",
                                                            color = Color.GREEN
                                                        )
                                                    ),

                                                    elseBranches = arrayOf(
                                                        ElseRoot(
                                                            next = SimpleNode(
                                                                text = "C_leaf_1",
                                                                color = Color.GRAY
                                                            )
                                                        )
                                                    )
                                                )
                                            )
                                        ),

                                        elseBranches = arrayOf(
                                            ElseRoot(
                                                next = SimpleNode(
                                                    text = "C_then_else",
                                                    color = Color.DKGRAY,
                                                    next = SimpleNode(
                                                        text = "C_leaf_2",
                                                        color = Color.GRAY
                                                    )
                                                )
                                            )
                                        )
                                    )
                                )
                            ),

                            elseBranches = arrayOf(
                                ElseRoot(
                                    next = SimpleNode(
                                        text = "C_else_1",
                                        color = Color.YELLOW,
                                        next = RuleTreeConditionNode(
                                            text = "C_else_cond_B2",
                                            color = Color.BLUE,

                                            thenBranch = ThanRoot(
                                                next = SimpleNode(
                                                    text = "D_then_1",
                                                    color = Color.CYAN,
                                                    next = SimpleNode(
                                                        text = "D_then_chain",
                                                        color = Color.CYAN,
                                                        next = RuleTreeConditionNode(
                                                            text = "D_deep_cond",
                                                            color = Color.MAGENTA,

                                                            thenBranch = ThanRoot(
                                                                next = SimpleNode(
                                                                    text = "D_deep_then",
                                                                    color = Color.GREEN
                                                                )
                                                            ),

                                                            elseBranches = arrayOf(
                                                                ElseRoot(
                                                                    next = SimpleNode(
                                                                        text = "D_leaf",
                                                                        color = Color.DKGRAY
                                                                    )
                                                                ),
                                                                ElseRoot(
                                                                    next = SimpleNode(
                                                                        text = "D_leaf",
                                                                        color = Color.DKGRAY
                                                                    )
                                                                ),
                                                                ElseRoot(
                                                                    next = SimpleNode(
                                                                        text = "D_leaf",
                                                                        color = Color.DKGRAY
                                                                    )
                                                                ),
                                                                ElseRoot(
                                                                    next = SimpleNode(
                                                                        text = "D_leaf",
                                                                        color = Color.DKGRAY
                                                                    )
                                                                ),
                                                                ElseRoot(
                                                                    next = SimpleNode(
                                                                        text = "D_leaf",
                                                                        color = Color.DKGRAY
                                                                    )
                                                                ),
                                                                ElseRoot(
                                                                    next = SimpleNode(
                                                                        text = "D_leaf",
                                                                        color = Color.DKGRAY
                                                                    )
                                                                )
                                                            )
                                                        )
                                                    )
                                                )
                                            ),

                                            elseBranches = arrayOf(
                                                ElseRoot(
                                                    next = SimpleNode(
                                                        text = "D_else_1",
                                                        color = Color.GRAY,
                                                        next = SimpleNode(
                                                            text = "D_else_chain",
                                                            color = Color.GRAY,
                                                            next = SimpleNode(
                                                                text = "D_else_tail",
                                                                color = Color.DKGRAY
                                                            )
                                                        )
                                                    )
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    )

}