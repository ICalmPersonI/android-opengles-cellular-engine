package com.calmperson.cellularautomaton

import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.color.Color.Companion.rgba888ToColor
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.*
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Constant.*
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.cond
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.const
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.lsb
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.lit
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.cm
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.cmLsb
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.eq
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.exp
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.greater
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.isIn
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.less
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue.Companion.sm
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTableFactory
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilder
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderFactory
import com.calmperson.cellular_engine.rule.builder.api.and
import com.calmperson.cellular_engine.rule.builder.api.or
import com.calmperson.cellular_engine.rule.builder.api.plus
import com.calmperson.cellular_engine.rule.builder.api.shl
import com.calmperson.cellular_engine.rule.builder.api.shr

enum class BuiltinCellularAutomatonRules {

    LIFE {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(Self.lsb).whenever(eq(1.lit)) {
                set(cmLsb()).whenever(isIn(2.lit, 3.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                set(cmLsb()).whenever(eq(3.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "Life",
                cellStateColorTable = cellStateColorTableFactory.create()
            )
        }
    },

    B3_S23 {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            val constants = mapOf(
                "stateNumber".const to 10.lit
            )

            return set(Self).whenever(eq(1.lit)) {
                set(cm(1.lit)).whenever(isIn(2.lit, 3.lit)) {
                    set(1.lit)
                } otherwise {
                    set(2.lit)
                }
            } otherwise {
                set(cm(1.lit)).whenever(eq(3.lit)) {
                    set(1.lit)
                } otherwise {
                    set(Self).doIf(greater(1.lit)) {
                        set("(self + 1) % stateNumber".exp)
                    }
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "B3/S23",
                constants = constants,
                cellStateColorTable = cellStateColorTableFactory.create()
                    .set(0, Color.BLACK)
                    .set(1, rgba888ToColor(0x800F2F))
                    .set(2, rgba888ToColor(0xA4133C))
                    .set(3, rgba888ToColor(0xC9184A))
                    .set(4, rgba888ToColor(0xFF4D6D))
                    .set(5, rgba888ToColor(0xFF758F))
                    .set(6, rgba888ToColor(0xFF8FA3))
                    .set(7, rgba888ToColor(0xFFB3C1))
                    .set(8, rgba888ToColor(0xFFCCD5))
                    .set(9, rgba888ToColor(0xFFF0F3))

            )
        }
    },

    VOTE {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return (set(CountMooreLsb) + Self.lsb).whenever(isIn(0.lit, 1.lit, 2.lit, 3.lit, 5.lit)) {
                set("(self << 1) | 0".exp)
            } otherwise {
                (set(CountMooreLsb) + Self.lsb).whenever(isIn(4.lit, 6.lit, 7.lit, 8.lit, 9.lit)) {
                    set("(self << 1) | 1".exp)
                } otherwise {
                    set(1.lit)
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "Vote",
                cellStateColorTable = cellStateColorTableFactory.create(
                    start = rgba888ToColor(0xfbf8cc),
                    end = rgba888ToColor(0xfbf8cc)
                )
            )
        }
    },

    STAR_WARS {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            val constants = mapOf(
                "stateNumber".const to 10.lit
            )

            return set(Self).whenever(eq(0.lit)) {
                set(cm(1.lit)).whenever(eq(2.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                set(Self).whenever(eq(1.lit)) {
                    set(cm(1.lit)).whenever(isIn(3.lit, 4.lit, 5.lit)) {
                        set(1.lit)
                    } otherwise {
                        set(2.lit)
                    }
                } otherwise {
                    set("(self + 1) % stateNumber".exp)
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "Star Wars",
                constants = constants,
                cellStateColorTable = cellStateColorTableFactory.create()
                    .set(0, Color.BLACK)
                    .set(1, rgba888ToColor(0xf94144))
                    .set(2, rgba888ToColor(0xf3722c))
                    .set(3, rgba888ToColor(0xf8961e))
                    .set(4, rgba888ToColor(0xf9844a))
                    .set(5, rgba888ToColor(0xf9c74f))
                    .set(6, rgba888ToColor(0x90be6d))
                    .set(7, rgba888ToColor(0x43aa8b))
                    .set(8, rgba888ToColor(0x4d908e))
                    .set(9, rgba888ToColor(0x577590))
            )
        }
    },

    HODGE {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(Self).whenever(eq(0.lit)) {
                set(sm()).whenever(less(5.lit)) {
                    set(0.lit)
                } otherwise {
                    set(sm()).whenever(less(100.lit)) {
                        set(2.lit)
                    } otherwise {
                        set(3.lit)
                    }
                }
            } otherwise {
                set(Self).whenever(eq(31.lit)) {
                    set(0.lit)
                } otherwise {
                    set(0.lit).doIf("(self > 0) && (self < 31)".cond) {
                        (((set(sm()) shr 3.lit) + 5.lit) and 255.lit).doIf(greater(31.lit)) {
                            set(31.lit)
                        }
                    }
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "Hodge",
                cellStateColorTable = cellStateColorTableFactory.create()
                    .set(0, rgba888ToColor(0x36566d))
                    .set(1, rgba888ToColor(0x357988))
                    .set(2, rgba888ToColor(0xafc5a1))
                    .set(3, rgba888ToColor(0xfdcd7b))
                    .set(4, rgba888ToColor(0x8f4953))
                    .set(5, rgba888ToColor(0x7a825d))
                    .set(6, rgba888ToColor(0x3a584a))
                    .set(7, rgba888ToColor(0x62808a))
                    .set(8, rgba888ToColor(0x203740))
                    .set(9, rgba888ToColor(0xaedbda))
                    .set(10, rgba888ToColor(0x4f6d7a))
                    .set(11, rgba888ToColor(0x5b8e7d))
                    .set(12, rgba888ToColor(0xd4a373))
                    .set(13, rgba888ToColor(0xc1666b))
                    .set(14, rgba888ToColor(0x6d597a))
                    .set(15, rgba888ToColor(0x457b9d))
                    .set(16, rgba888ToColor(0x2a9d8f))
                    .set(17, rgba888ToColor(0xe9c46a))
                    .set(18, rgba888ToColor(0xf4a261))
                    .set(19, rgba888ToColor(0xe76f51))
                    .set(20, rgba888ToColor(0x264653))
                    .set(21, rgba888ToColor(0x606c38))
                    .set(22, rgba888ToColor(0x283618))
                    .set(23, rgba888ToColor(0xbc6c25))
                    .set(24, rgba888ToColor(0xdda15e))
                    .set(25, rgba888ToColor(0x9b5de5))
                    .set(26, rgba888ToColor(0x00b4d8))
                    .set(27, rgba888ToColor(0x90be6d))
                    .set(28, rgba888ToColor(0xf9c74f))
                    .set(29, rgba888ToColor(0xf9844a))
                    .set(30, rgba888ToColor(0xf94144))
            )
        }
    },

    B3_S12345 {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(Self.lsb).whenever(eq(1.lit)) {
                set(cmLsb()).whenever(isIn(1.lit, 2.lit, 3.lit, 4.lit, 5.lit)) {
                    set(Self)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                set(Self.lsb).doIf(eq(0.lit)) {
                    set(cmLsb()).whenever(eq(3.lit)) {
                        set(1.lit)
                    } otherwise {
                        set(0.lit)
                    }
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "B3/S12345",
                cellStateColorTable = cellStateColorTableFactory.create()
            )
        }
    },

    B368_S245 {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(Self.lsb).whenever(eq(1.lit)) {
                set(cmLsb()).whenever(isIn(2.lit, 4.lit, 5.lit)) {
                    set(Self)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                set(cmLsb()).whenever(isIn(3.lit, 6.lit, 8.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "B368/S245",
                cellStateColorTable = cellStateColorTableFactory.create()
            )
        }
    },

    HIGH_LIFE {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(Self.lsb).whenever(eq(1.lit)) {
                set(cmLsb()).whenever(isIn(2.lit, 3.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                set(cmLsb()).whenever(isIn(3.lit, 6.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "High life",
                cellStateColorTable = cellStateColorTableFactory.create()
            )
        }
    },

    SEEDS {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(Self.lsb).whenever(eq(0.lit)) {
                set(cmLsb()).whenever(eq(2.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                set(0.lit)
            } buildWith RuleBuilder.RuleConfig(
                name = "Seeds",
                cellStateColorTable = cellStateColorTableFactory.create()
            )
        }
    },

    DAY_AND_NIGHT {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(Self.lsb).whenever(eq(0.lit)) {
                set(cmLsb()).whenever(isIn(3.lit, 6.lit, 7.lit, 8.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                set(cmLsb()).whenever(isIn(3.lit, 4.lit, 6.lit, 7.lit, 8.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "Day and night",
                cellStateColorTable = cellStateColorTableFactory.create()
                    .set(0, Color.BLACK)
                    .set(1, rgba888ToColor(0xfdffb6))
            )
        }
    },

    FREDKINS_REPLICATOR {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(cmLsb()).whenever(isIn(1.lit, 3.lit, 5.lit, 7.lit)) {
                set(1.lit)
            } otherwise {
                set(0.lit)
            } buildWith RuleBuilder.RuleConfig(
                name = "Fredkin's Replicator",
                cellStateColorTable = cellStateColorTableFactory.create()
            )
        }
    },

    MAJORITY {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(cmLsb()).plus(Self.lsb).whenever(greater(3.lit)) {
                set(1.lit)
            } otherwise {
                set(0.lit)
            } buildWith RuleBuilder.RuleConfig(
                name = "Majority",
                cellStateColorTable = cellStateColorTableFactory.create()
            )
        }
    },

    BRAIN {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(Self).whenever(eq(2.lit)) {
                set(0.lit)
            } otherwise {
                set(Self).whenever(eq(1.lit)) {
                    set(2.lit)
                } otherwise {
                    set(cmLsb()).whenever(eq(2.lit)) {
                        set(1.lit)
                    } otherwise {
                        set(0.lit)
                    }
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "Brain",
                cellStateColorTable = cellStateColorTableFactory.create()
                    .set(0, rgba888ToColor(0x0a1045))
                    .set(1, rgba888ToColor(0xd91770))
                    .set(2, rgba888ToColor(0x1ac9b4))
            )
        }
    },

    FRACTAL {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set("ne + nw + se + sw + ((self >> 1) & 1) & 1".exp).whenever(eq(1.lit)) {
                set(1.lit) or "((self & 1) << 1)".exp
            } otherwise {
                set(0.lit) or "((self & 1) << 1)".exp
            } buildWith RuleBuilder.RuleConfig(
                name = "Fractal",
                cellStateColorTable = cellStateColorTableFactory.create()
            )
        }
    },

    FRED_MEM {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return (set(Self) shl 1.lit) or "(nw + n + ne + w + self + e + sw + s + se) & 1".exp buildWith RuleBuilder.RuleConfig(
                name = "Fredmem",
                cellStateColorTable = cellStateColorTableFactory.create()
            )
        }
    },

    VENUS {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(Self).and(3.lit).whenever(eq(0.lit)) {
                set("2 * ((nw & 1) ^ (sw & 1)) + (w & 1)".exp)
            } otherwise {
                set(Self).and(3.lit).whenever(eq(1.lit)) {
                    set("2 * ((nw & 1) ^ (ne & 1)) + (n & 1)".exp)
                } otherwise {
                    set(Self).and(3.lit).whenever(eq(2.lit)) {
                        set("2 * ((ne & 1) ^ (se & 1)) + (e & 1)".exp)
                    } otherwise {
                        set(Self).and(3.lit).whenever(eq(3.lit)) {
                            set("2 * ((se & 1) ^ (sw & 1)) + (s & 1)".exp)
                        } otherwise {
                            set(0.lit)
                        }
                    }
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "Venus",
                cellStateColorTable = cellStateColorTableFactory.create(
                    start = rgba888ToColor(0xe5d9f2),
                    end = rgba888ToColor(0x7371fc),
                )
            )
        }
    },

    CYCLIC {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            val constants = mapOf(
                "stateNumber".const to 5.lit
            )

            return set(cm("(self + 1) % stateNumber".exp)).whenever(greater(0.lit)) {
                set("(self + 1) % stateNumber".exp)
            } otherwise {
                set(Self)
            } buildWith RuleBuilder.RuleConfig(
                name = "Cyclic",
                constants = constants,
                cellStateColorTable = cellStateColorTableFactory.create()
                    .set(0, rgba888ToColor(0x40f99b))
                    .set(1, rgba888ToColor(0xd61707d))
                    .set(2, rgba888ToColor(0x9d69a3))
                    .set(3, rgba888ToColor(0xf5fbef))
                    .set(4, rgba888ToColor(0xe85d75))
            )
        }
    },

    GREENBERG_HASTINGS {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            val constants = mapOf(
                "stateNumber".const to 30.lit
            )

            return set(Self).whenever(eq(0.lit)) {
                set(cm(1.lit)).whenever(greater(0.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                set("(self + 1) % stateNumber".exp)
            } buildWith RuleBuilder.RuleConfig(
                name = "Greenberg–Hastings",
                constants = constants,
                cellStateColorTable = cellStateColorTableFactory.create()
                    .set(0, rgba888ToColor(0x0a1045))
                    .set(1, rgba888ToColor(0x0c0b4f))
                    .set(2, rgba888ToColor(0x170c5a))
                    .set(3, rgba888ToColor(0x230e64))
                    .set(4, rgba888ToColor(0x320f6e))
                    .set(5, rgba888ToColor(0x431079))
                    .set(6, rgba888ToColor(0x561183))
                    .set(7, rgba888ToColor(0x6b128e))
                    .set(8, rgba888ToColor(0x831398))
                    .set(9, rgba888ToColor(0x9c13a3))
                    .set(10, rgba888ToColor(0xae14a3))
                    .set(11, rgba888ToColor(0xb8159a))
                    .set(12, rgba888ToColor(0xc3168e))
                    .set(13, rgba888ToColor(0xce1680))
                    .set(14, rgba888ToColor(0xd91770))
                    .set(15, rgba888ToColor(0xd91770))
                    .set(16, rgba888ToColor(0xd81794))
                    .set(17, rgba888ToColor(0xd717b8))
                    .set(18, rgba888ToColor(0xd018d6))
                    .set(19, rgba888ToColor(0xab18d4))
                    .set(20, rgba888ToColor(0x8718d3))
                    .set(21, rgba888ToColor(0x6318d2))
                    .set(22, rgba888ToColor(0x3f19d1))
                    .set(23, rgba888ToColor(0x1d19d0))
                    .set(24, rgba888ToColor(0x1938cf))
                    .set(25, rgba888ToColor(0x195ace))
                    .set(26, rgba888ToColor(0x197ccc))
                    .set(27, rgba888ToColor(0x1a9dcb))
                    .set(28, rgba888ToColor(0x1abeca))
                    .set(29, rgba888ToColor(0x1ac9b4))
            )
        }
    },

    HOURGLASS {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            return set(
                "16 * (w & 1) + 8 * (e & 1) + 4 * (n & 1) + 2 * (s & 1) + (self & 1)".exp
            ).whenever(isIn(
                1.lit, 2.lit, 3.lit, 11.lit, 21.lit, 25.lit, 29.lit, 30.lit, 31.lit
            )) {
                set(1.lit)
            } otherwise {
                set(0.lit)
            } buildWith RuleBuilder.RuleConfig(
                name = "Hourglass",
                cellStateColorTable = cellStateColorTableFactory.create()
            )
        }
    },

    NLUKY {
        override fun RuleBuilderFactory.build(
            cellStateColorTableFactory: CellStateColorTableFactory
        ): Rule {
            val constants = mapOf(
                "N".const to 8.lit,
                "L".const to 2.lit,
                "U".const to 3.lit,
                "K".const to 2.lit,
                "Y".const to 2.lit
            )

            return set(Self).whenever(eq(0.lit)) {
                set(sm()).whenever("(L <= acc) && (acc <= U)".cond) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                set(Self).whenever(eq(1.lit)) {
                    set(sm()).whenever("(K <= acc) && (acc <= Y)".cond) {
                        set(1.lit)
                    } otherwise {
                        set(2.lit)
                    }
                } otherwise {
                    set(Self.lsb).whenever("(acc == 0) && (0 < self) && (self < (2 * N))".cond) {
                        set(Self) + 2.lit
                    } otherwise {
                        set(0.lit)
                    }
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "NLUKY",
                constants = constants,
                cellStateColorTable = cellStateColorTableFactory.create(
                    start = rgba888ToColor(0x5bc0eb),
                    end = rgba888ToColor(0xb9314f),
                )
            )
        }
    };

    abstract fun RuleBuilderFactory.build(
        cellStateColorTableFactory: CellStateColorTableFactory
    ): Rule
}