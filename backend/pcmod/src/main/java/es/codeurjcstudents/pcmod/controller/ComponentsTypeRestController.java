package es.codeurjcstudents.pcmod.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.codeurjcstudents.pcmod.enums.ComponentType;

/**
 * REST controller exposing available hardware component categories under {@code /api/v1/component-types}.
 */
@RestController
@RequestMapping("/api/v1/component-types")
public class ComponentsTypeRestController {

  /**
   * Retrieves all defined {@link ComponentType} values.
   *
   * @return Array containing every {@link ComponentType} enum constant.
   */
  @GetMapping
  public ComponentType[] getComponentTypes() {
    return ComponentType.values();
  }
  
}
