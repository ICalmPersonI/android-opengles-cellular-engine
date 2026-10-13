package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleFactory
import com.calmperson.cellular_engine.rule.api.color_scheme.ColorSchemeFactory
import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.impl.shader.RuleInitialStateShaderGenerator
import com.calmperson.cellular_engine.rule.impl.shader.RuleTransitionShaderGenerator
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class RuleFactoryImpl(
    private val initialStateShaderGenerator: RuleInitialStateShaderGenerator,
    private val transitionShaderGenerator: RuleTransitionShaderGenerator,
    private val colorSchemeFactory: ColorSchemeFactory,
) : RuleFactory {

    override fun createCommited(
        id: Uuid,
        name: String,
        source: String,
        isDeletable: Boolean,
        ruleDefinition: RuleDefinition
    ): Rule.Commited = CommitedRule(
        id = id,
        name = name,
        stateStruct = Rule.Commited.StateStruct(
            fields = ruleDefinition.struct.fields.map {
                Rule.Commited.StateStruct.Field(
                    name = it.name,
                    valueRange = 0 until (1 shl it.bits),
                    mask = it.mask,
                    offset = it.offset
                )
            }
        ),
        isDeletable = isDeletable,
        colorScheme = colorSchemeFactory.of(ruleDefinition.struct, ruleDefinition.colorScheme),
        initialStateShader = Rule.InitialStateShader(initialStateShaderGenerator.generate(ruleDefinition.initialState, ruleDefinition.struct)),
        transitionShader = Rule.TransitionShader(transitionShaderGenerator.generate(ruleDefinition)),
        source = source
    )

    override fun createDraft(
        id: Uuid,
        name: String,
        source: String,
        isDeletable: Boolean
    ): Rule.Draft = DraftRule(
        id = id,
        name = name,
        source = source,
        isDeletable = isDeletable
    )

}