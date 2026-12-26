package com.alger.music.data.parser

import android.util.Log
import com.alger.music.data.model.Platform

/**
 * 音源策略工厂
 * 负责管理和提供可用的音源解析策略
 */
class MusicSourceStrategyFactory(
    private val strategies: List<MusicSourceStrategy>
) {
    companion object {
        private const val TAG = "MusicSourceStrategyFactory"
    }
    
    /**
     * 获取可用的解析策略
     * @param sources 音源列表
     * @param enabledSources 已启用的音源列表
     * @param customApiEnabled 是否启用自定义API
     * @return 排序后的可用策略列表（按优先级排序）
     */
    fun getAvailableStrategies(
        sources: List<Platform>,
        enabledSources: List<Platform> = emptyList(),
        customApiEnabled: Boolean = false
    ): List<MusicSourceStrategy> {
        val availableStrategies = strategies
            .filter { strategy -> 
                strategy.canHandle(sources, enabledSources, customApiEnabled)
            }
            .sortedBy { strategy -> strategy.priority }
        
        Log.d(TAG, "可用策略: ${availableStrategies.map { it.name }}")
        
        return availableStrategies
    }
    
    /**
     * 获取所有策略
     */
    fun getAllStrategies(): List<MusicSourceStrategy> {
        return strategies.sortedBy { it.priority }
    }
    
    /**
     * 获取指定名称的策略
     * @param name 策略名称
     * @return 策略实例，不存在返回null
     */
    fun getStrategyByName(name: String): MusicSourceStrategy? {
        return strategies.find { it.name == name }
    }
    
    /**
     * 获取最高优先级的策略
     */
    fun getHighestPriorityStrategy(): MusicSourceStrategy? {
        return strategies.minByOrNull { it.priority }
    }
    
    /**
     * 获取策略数量
     */
    fun getStrategyCount(): Int {
        return strategies.size
    }
}