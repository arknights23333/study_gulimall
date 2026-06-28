/**
 * Copyright (c) 2016-2019 人人开源 All rights reserved.
 *
 * https://www.renren.io
 *
 * 版权所有，侵权必究！
 */

package com.common.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.apache.http.HttpStatus;

import java.util.HashMap;
import java.util.Map;

/**
 * 返回数据
 *
 * @author Mark sunlightcs@gmail.com
 */
public class R extends HashMap<String, Object> {
	private static final long serialVersionUID = 1L;

	public R() {
		put("code", 0);
		put("msg", "success");
	}

	/**
	 * 从 HashMap 的 "data" 键取出数据，调用方需自行强转类型
	 */
	@SuppressWarnings("unchecked")
	public <T> T getData() {
		return (T) this.get("data");
	}

	/**
	 * 使用 TypeReference 精准反序列化，解决 Feign 远程调用时泛型丢失问题
	 */
	public <T> T getData(TypeReference<T> typeReference) {
		Object data = get("data"); // 默认是 LinkedHashMap/ArrayList
		String s = JSON.toJSONString(data);
		T t = JSON.parseObject(s, typeReference);
		return t;
	}

	/**
	 * 从指定 key 取值，用 TypeReference 精准反序列化
	 */
	public <T> T getData(String key, TypeReference<T> typeReference) {
		Object data = get(key); // 默认是 LinkedHashMap/ArrayList
		String s = JSON.toJSONString(data);
		T t = JSON.parseObject(s, typeReference);
		return t;
	}

	/**
	 * 将数据存入 HashMap 的 "data" 键，返回 this 支持链式调用
	 */
	public R setData(Object data) {
		put("data", data);
		return this;
	}

	public static R error() {
		return error(HttpStatus.SC_INTERNAL_SERVER_ERROR, "未知异常，请联系管理员");
	}

	public static R error(String msg) {
		return error(HttpStatus.SC_INTERNAL_SERVER_ERROR, msg);
	}

	public static R error(int code, String msg) {
		R r = new R();
		r.put("code", code);
		r.put("msg", msg);
		return r;
	}

	public static R ok(String msg) {
		R r = new R();
		r.put("msg", msg);
		return r;
	}

	public static R ok(Map<String, Object> map) {
		R r = new R();
		r.putAll(map);
		return r;
	}

	public static R ok() {
		return new R();
	}

	public R put(String key, Object value) {
		super.put(key, value);
		return this;
	}

	public Integer getCode() {
		return (Integer) this.get("code");
	}
}
