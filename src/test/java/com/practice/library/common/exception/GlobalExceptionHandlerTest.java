package com.practice.library.common.exception;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@WebMvcTest(GlobalExceptionHandlerTest.ThrowingController.class)
@Import(GlobalExceptionHandlerTest.ThrowingController.class)
public class GlobalExceptionHandlerTest {
	
    private static final ResultMatcher PROBLEM_JSON =
            content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
	
	@Autowired
	MockMvc mockMvc;
	
	@RestController
    public static class ThrowingController {

        @GetMapping("/test/not-found")
        public void notFound() { throw new ResourceNotFoundException("book.not.exists", null); }

        @GetMapping("/test/business-rule")
        public void businessRule() { throw new BusinessRuleException("member.already.exists", List.of("ejemplo@prueba.com")); }

        @GetMapping("/test/data-integrity")
        public void dataIntegrity() {
            throw new DataIntegrityViolationException("Clave duplicada.");
        }

        @GetMapping("/test/unexpected")
        public void unexpected() { throw new IllegalStateException("Detalle interno."); }

        @GetMapping("/test/typed/{id}")
        public void typed(@PathVariable long id) {}

        @GetMapping("/test/required-param")
		public void requiredParam(@RequestParam String q) {}
        
        @PostMapping("/test/validated")
        public void validated(@Valid @RequestBody SampleRequest request) {}
    }

    record SampleRequest(@NotBlank String name, @Positive int quantity) {}
    
    @Test
    void notFound_returns404AsProblemDetail() throws Exception {
        mockMvc.perform(get("/test/not-found"))
	        .andExpect(status().isNotFound())
	        .andExpect(PROBLEM_JSON)
	        .andExpect(jsonPath("$.type").value("/errors/resource-not-found"))
	        .andExpect(jsonPath("$.detail").value("Libro inexistente."));
    }
    
    @Test
    void businessRule_returns400_withMessageArgumentsReplaced() throws Exception {
    	mockMvc.perform(get("/test/business-rule"))
    		.andExpect(status().isBadRequest())
    		.andExpect(jsonPath("$.detail").value("Ya existe un socio con el email: ejemplo@prueba.com"));
    }

    @Test
    void dataIntegrity_returns409WithoutLeakingInternals() throws Exception {
        mockMvc.perform(get("/test/data-integrity"))
	        .andExpect(status().isConflict())
	        .andExpect(PROBLEM_JSON)
	        .andExpect(jsonPath("$.detail").value("La operación no pudo completarse porque "
	        		+ "atenta contra la integridad de los datos (ej: valor duplicado o registro relacionado)."));
    }

    @Test
    void unexpectedException_returns500WithGenericDetail() throws Exception {
        mockMvc.perform(get("/test/unexpected"))
	        .andExpect(status().isInternalServerError())
	        .andExpect(PROBLEM_JSON)
	        .andExpect(jsonPath("$.detail").value("El servidor no pudo procesar la solicitud."));
    }
    
    @Test
	void invalidBody_returns400_withFieldErrors() throws Exception {
		mockMvc.perform(post("/test/validated")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\": \"\", \"quantity\": -1}"))
			.andExpect(status().isBadRequest())
			.andExpect(PROBLEM_JSON)
			.andExpect(jsonPath("$.type").value("/errors/not-valid"))
			.andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("name", "quantity")))
			.andExpect(jsonPath("$.errors[*].message", everyItem(notNullValue())));
	}
    
    @Test
    void malformedJson_returns400_withProblemJsonFormat() throws Exception {
    	mockMvc.perform(post("/test/validated")
    			.contentType(MediaType.APPLICATION_JSON)
    			.content("{\"name:\""))
    		.andExpect(status().isBadRequest())
    		.andExpect(PROBLEM_JSON)
    		.andExpect(jsonPath("$.status").value(400));
    }
    
    @Test
    void wrongPathVariableType_returns400() throws Exception {
    	mockMvc.perform(get("/test/typed/abc"))
    		.andExpect(status().isBadRequest())
    		.andExpect(PROBLEM_JSON)
    		.andExpect(jsonPath("$.status").value(400));
    }
    
    @Test
	void missingRequiredParam_returns400() throws Exception {
		mockMvc.perform(get("/test/required-param"))
			.andExpect(status().isBadRequest())
			.andExpect(PROBLEM_JSON)
			.andExpect(jsonPath("$.status").value(400));
	}
    
    @Test
    void unknownRoute_returns404() throws Exception {
    	mockMvc.perform(get("/test/inexistente"))
    		.andExpect(status().isNotFound())
    		.andExpect(PROBLEM_JSON)
    		.andExpect(jsonPath("$.status").value(404));
    }
    
    @Test
    void wrongHttpMethod_returns405_withAllowHeader() throws Exception {
    	mockMvc.perform(post("/test/not-found"))
        	.andExpect(status().isMethodNotAllowed())
        	.andExpect(PROBLEM_JSON)
        	.andExpect(header().string(HttpHeaders.ALLOW, containsString("GET")));
    }
    
    @Test
    void unsupportedMediaType_returns415() throws Exception {
        mockMvc.perform(post("/test/validated")
                .contentType(MediaType.TEXT_PLAIN)
                .content("prueba"))
            .andExpect(status().isUnsupportedMediaType())
            .andExpect(PROBLEM_JSON);
    }    
}
