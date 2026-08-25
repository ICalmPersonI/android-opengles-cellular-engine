package com.calmperson.cellularautomaton

import com.calmperson.cellular_engine.rule.api.RuleNodeValue.*
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Constant.*
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleBuilder
import com.calmperson.cellular_engine.rule.api.RuleBuilderFactory
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.cond
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.const
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.lsb
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.lit
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.cm
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.cmLsb
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.eq
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.exp
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.greater
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.isIn
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.less
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Companion.sm
import com.calmperson.cellular_engine.rule.api.and
import com.calmperson.cellular_engine.rule.api.plus
import com.calmperson.cellular_engine.rule.api.rem
import com.calmperson.cellular_engine.rule.api.shl
import com.calmperson.cellular_engine.rule.api.or
import com.calmperson.cellular_engine.rule.api.shr
import com.calmperson.cellular_engine.rule.api.xor
import com.calmperson.cellular_engine.rule.api.times

enum class BuiltinCellularAutomatonRules {

    LIFE {
        override fun RuleBuilderFactory.build(): Rule {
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
            } buildWith RuleBuilder.RuleConfig("Life")
        }
    },

    B3_S23 {
        override fun RuleBuilderFactory.build(): Rule {
            val constants = mapOf(
                "stateNumber".const to 5.lit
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
                        (set(Self) + 1.lit) % "stateNumber".const
                    }
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "B3/S23",
                constants = constants
            )
        }
    },

    VOTE {
        override fun RuleBuilderFactory.build(): Rule {
            return (set(CountMooreLsb) + Self.lsb).whenever(isIn(0.lit, 1.lit, 2.lit, 3.lit, 5.lit)) {
                (set(Self) shl 1.lit) or 0.lit
            } otherwise {
                (set(CountMooreLsb) + Self.lsb).whenever(isIn(4.lit, 6.lit, 7.lit, 8.lit, 9.lit)) {
                    (set(Self) shl 1.lit) or 1.lit
                } otherwise {
                    set(1.lit)
                }
            } buildWith RuleBuilder.RuleConfig("Vote")
        }
    },

    STAR_WARS {
        override fun RuleBuilderFactory.build(): Rule {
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
                    (set(Self) + 1.lit) % "stateNumber".const
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "Star Wars",
                constants = constants
            )
        }
    },

    HODGE {
        override fun RuleBuilderFactory.build(): Rule {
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
                    set(0.lit).doIf("(self > 0u) && (self < 31u)".cond) {
                        (((set(sm()) shr 3.lit) + 5.lit) and 255.lit).doIf(greater(31.lit)) {
                            set(31.lit)
                        }
                    }
                }
            } buildWith RuleBuilder.RuleConfig("Hodge")
        }
    },

    B3_S12345 {
        override fun RuleBuilderFactory.build(): Rule {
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
            } buildWith RuleBuilder.RuleConfig("B3/S12345")
        }
    },

    B368_S245 {
        override fun RuleBuilderFactory.build(): Rule {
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
            } buildWith RuleBuilder.RuleConfig("B368/S245")
        }
    },

    HIGH_LIFE {
        override fun RuleBuilderFactory.build(): Rule {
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
            } buildWith RuleBuilder.RuleConfig("High life")
        }
    },

    SEEDS {
        override fun RuleBuilderFactory.build(): Rule {
            return set(Self.lsb).whenever(eq(0.lit)) {
                set(cmLsb()).whenever(eq(2.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                set(0.lit)
            } buildWith RuleBuilder.RuleConfig("Seeds")
        }
    },

    DAY_AND_NIGHT {
        override fun RuleBuilderFactory.build(): Rule {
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
            } buildWith RuleBuilder.RuleConfig("Day and night")
        }
    },

    FREDKINS_REPLICATOR {
        override fun RuleBuilderFactory.build(): Rule {
            return set(cmLsb()).whenever(isIn(1.lit, 3.lit, 5.lit, 7.lit)) {
                set(1.lit)
            } otherwise {
                set(0.lit)
            } buildWith RuleBuilder.RuleConfig("Fredkin's Replicator")
        }
    },

    MAJORITY {
        override fun RuleBuilderFactory.build(): Rule {
            return set(cmLsb()).plus(Self.lsb).whenever(greater(3.lit)) {
                set(1.lit)
            } otherwise {
                set(0.lit)
            } buildWith RuleBuilder.RuleConfig("Majority")
        }
    },

    BRAIN {
        override fun RuleBuilderFactory.build(): Rule {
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
            } buildWith RuleBuilder.RuleConfig("Brain")
        }
    },

    FRACTAL {
        override fun RuleBuilderFactory.build(): Rule {
            return set("ne + nw + se + sw + ((self >> 1u) & 1u) & 1u".exp).whenever(eq(1.lit)) {
                set(1.lit) or "((self & 1u) << 1u)".exp
            } otherwise {
                set(0.lit) or "((self & 1u) << 1u)".exp
            } buildWith RuleBuilder.RuleConfig("Fractal")
        }
    },

    FRED_MEM {
        override fun RuleBuilderFactory.build(): Rule {
            return (set(Self) shl 1.lit) or "(nw + n + ne + w + self + e + sw + s + se) & 1u".exp buildWith RuleBuilder.RuleConfig("Fredmem")
        }
    },

    VENUS {
        override fun RuleBuilderFactory.build(): Rule {
            return set(Self).and(3.lit).whenever(eq(0.lit)) {
                ((set(Nw.lsb) xor Sw.lsb) * 2.lit) + W.lsb
            } otherwise {
                set(Self).and(3.lit).whenever(eq(1.lit)) {
                    ((set(Nw.lsb) xor Ne.lsb) * 2.lit) + N.lsb
                } otherwise {
                    set(Self).and(3.lit).whenever(eq(2.lit)) {
                        ((set(Ne.lsb) xor Se.lsb) * 2.lit) + E.lsb
                    } otherwise {
                        set(Self).and(3.lit).whenever(eq(3.lit)) {
                            ((set(Se.lsb) xor Sw.lsb) * 2.lit) + S.lsb
                        } otherwise {
                            set(0.lit)
                        }
                    }
                }
            } buildWith RuleBuilder.RuleConfig("Venus")
        }
    },

    CYCLIC {
        override fun RuleBuilderFactory.build(): Rule {
            val constants = mapOf(
                "stateNumber".const to 5.lit
            )

            return set(cm("(self + 1u) % stateNumber".exp)).whenever(greater(0.lit)) {
                set("(self + 1u) % stateNumber".exp)
            } otherwise {
                set(Self)
            } buildWith RuleBuilder.RuleConfig(
                name = "Cyclic",
                constants = constants
            )
        }
    },

    GREENBERG_HASTINGS {
        override fun RuleBuilderFactory.build(): Rule {
            return set(Self).whenever(eq(0.lit)) {
                set(cm(1.lit)).whenever(greater(0.lit)) {
                    set(1.lit)
                } otherwise {
                    set(0.lit)
                }
            } otherwise {
                (set(Self) + 1.lit) % 30.lit
            } buildWith RuleBuilder.RuleConfig("Greenberg–Hastings")
        }
    },

    HOURGLASS {
        override fun RuleBuilderFactory.build(): Rule {
            return set(
                "16u * (w & 1u) + 8u * (e & 1u) + 4u * (n & 1u) + 2u * (s & 1u) + (self & 1u)".exp
            ).whenever(isIn(
                1.lit, 2.lit, 3.lit, 11.lit, 21.lit, 25.lit, 29.lit, 30.lit, 31.lit
            )) {
                set(1.lit)
            } otherwise {
                set(0.lit)
            } buildWith RuleBuilder.RuleConfig("Hourglass")
        }
    },

    NLUKY {
        override fun RuleBuilderFactory.build(): Rule {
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
                    set(Self.lsb).whenever("(acc == 0u) && (0u < self) && (self < (2u * N))".cond) {
                        set(Self) + 2.lit
                    } otherwise {
                        set(0.lit)
                    }
                }
            } buildWith RuleBuilder.RuleConfig(
                name = "NLUKY",
                constants = constants
            )
        }
    };

    abstract fun RuleBuilderFactory.build(): Rule
}