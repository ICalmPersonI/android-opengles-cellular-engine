package com.calmperson.rule

interface Rule {
    val id: Long
    val name: String
    val fragmentShader: String
    val root: RuleNode?
    val nodeCount: Int

}