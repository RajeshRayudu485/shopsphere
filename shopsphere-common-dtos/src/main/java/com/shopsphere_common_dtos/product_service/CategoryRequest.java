package com.shopsphere_common_dtos.product_service;

public class CategoryRequest {

    private String name;
    private String description;
	public CategoryRequest() {
		super();
	}
	public CategoryRequest(String name, String description) {
		super();
		this.name = name;
		this.description = description;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
     
}
