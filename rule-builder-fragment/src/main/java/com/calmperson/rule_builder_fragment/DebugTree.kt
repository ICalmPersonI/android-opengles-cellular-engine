import android.graphics.Color
import com.calmperson.rule_builder_fragment.RuleTreeConditionNode
import com.calmperson.rule_builder_fragment.SimpleNode

object DebugTree {

    val root =
        RuleTreeConditionNode(
            text = "root_condition",
            color = Color.RED,

            thenBranch = SimpleNode(
                text = "root_then",
                color = Color.GREEN,
                next = RuleTreeConditionNode(
                    text = "root_then_cond_A",
                    color = Color.BLUE,

                    thenBranch = SimpleNode(
                        text = "A_then_1",
                        color = Color.CYAN,
                        next = SimpleNode(
                            text = "A_then_2",
                            color = Color.CYAN,
                            next = RuleTreeConditionNode(
                                text = "A_deep_cond_1",
                                color = Color.MAGENTA,

                                thenBranch = SimpleNode(
                                    text = "A_deep_then_1",
                                    color = Color.GREEN,
                                    next = SimpleNode(
                                        text = "A_deep_then_tail",
                                        color = Color.GRAY
                                    )
                                ),

                                elseBranch = SimpleNode(
                                    text = "A_deep_else_1",
                                    color = Color.YELLOW,
                                    next = RuleTreeConditionNode(
                                        text = "A_deep_else_cond_2",
                                        color = Color.YELLOW,

                                        thenBranch = SimpleNode(
                                            text = "A_deep_else_then_2",
                                            color = Color.GREEN
                                        ),

                                        elseBranch = SimpleNode(
                                            text = "A_leaf_1",
                                            color = Color.DKGRAY
                                        )
                                    )
                                )
                            )
                        )
                    ),

                    elseBranch = SimpleNode(
                        text = "A_else_1",
                        color = Color.YELLOW,
                        next = RuleTreeConditionNode(
                            text = "A_else_cond_B",
                            color = Color.BLUE,

                            thenBranch = SimpleNode(
                                text = "B_then_1",
                                color = Color.CYAN,
                                next = RuleTreeConditionNode(
                                    text = "B_then_cond",
                                    color = Color.BLUE,

                                    thenBranch = SimpleNode(
                                        text = "B_then_then",
                                        color = Color.GREEN,
                                        next = SimpleNode(
                                            text = "B_leaf_1",
                                            color = Color.GRAY
                                        )
                                    ),

                                    elseBranch = SimpleNode(
                                        text = "B_then_else",
                                        color = Color.RED,
                                        next = RuleTreeConditionNode(
                                            text = "B_deep_cond",
                                            color = Color.MAGENTA,

                                            thenBranch = SimpleNode(
                                                text = "B_deep_then",
                                                color = Color.GREEN
                                            ),

                                            elseBranch = SimpleNode(
                                                text = "B_leaf_2",
                                                color = Color.DKGRAY
                                            )
                                        )
                                    )
                                )
                            ),

                            elseBranch = SimpleNode(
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

                                            thenBranch = SimpleNode(
                                                text = "B_chain_then",
                                                color = Color.GREEN,
                                                next = SimpleNode(
                                                    text = "B_leaf_3",
                                                    color = Color.GRAY
                                                )
                                            ),

                                            elseBranch = SimpleNode(
                                                text = "B_chain_else",
                                                color = Color.RED,
                                                next = RuleTreeConditionNode(
                                                    text = "B_chain_deep_cond",
                                                    color = Color.MAGENTA,

                                                    thenBranch = SimpleNode(
                                                        text = "B_chain_deep_then",
                                                        color = Color.GREEN
                                                    ),

                                                    elseBranch = SimpleNode(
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
            ),

            elseBranch = SimpleNode(
                text = "root_else",
                color = Color.RED,
                next = RuleTreeConditionNode(
                    text = "root_else_cond_A2",
                    color = Color.BLUE,

                    thenBranch = SimpleNode(
                        text = "C_then_1",
                        color = Color.CYAN,
                        next = RuleTreeConditionNode(
                            text = "C_then_cond",
                            color = Color.BLUE,

                            thenBranch = SimpleNode(
                                text = "C_then_then",
                                color = Color.GREEN,
                                next = RuleTreeConditionNode(
                                    text = "C_nested_cond",
                                    color = Color.MAGENTA,

                                    thenBranch = SimpleNode(
                                        text = "C_nested_then",
                                        color = Color.GREEN
                                    ),

                                    elseBranch = SimpleNode(
                                        text = "C_leaf_1",
                                        color = Color.GRAY
                                    )
                                )
                            ),

                            elseBranch = SimpleNode(
                                text = "C_then_else",
                                color = Color.DKGRAY,
                                next = SimpleNode(
                                    text = "C_leaf_2",
                                    color = Color.GRAY
                                )
                            )
                        )
                    ),

                    elseBranch = SimpleNode(
                        text = "C_else_1",
                        color = Color.YELLOW,
                        next = RuleTreeConditionNode(
                            text = "C_else_cond_B2",
                            color = Color.BLUE,

                            thenBranch = SimpleNode(
                                text = "D_then_1",
                                color = Color.CYAN,
                                next = SimpleNode(
                                    text = "D_then_chain",
                                    color = Color.CYAN,
                                    next = RuleTreeConditionNode(
                                        text = "D_deep_cond",
                                        color = Color.MAGENTA,

                                        thenBranch = SimpleNode(
                                            text = "D_deep_then",
                                            color = Color.GREEN
                                        ),

                                        elseBranch = SimpleNode(
                                            text = "D_leaf",
                                            color = Color.DKGRAY
                                        )
                                    )
                                )
                            ),

                            elseBranch = SimpleNode(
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
}