package study.common;

import java.time.LocalDate;
import lombok.NoArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.annotation.Configuration;
import study.dto.AddDayRequest;
import study.dto.DateResponse;

@Configuration
@NoArgsConstructor
public class Functions {

    /*@Bean
    @Description("Calculate a date after adding days from today")
    public Function<AddDayRequest, DateResponse> addDaysFromToday() {
        return request -> {
            LocalDate result = LocalDate.now().plusDays(request.days());
            return new DateResponse(result.toString());
        };
    }*/

    @Tool(description = "Calculate a date after adding days from today")
    public DateResponse addDaysFromToday(AddDayRequest request) {
        var result= LocalDate.now().plusDays(request.days());
        return new DateResponse(result.toString());
    }

}

