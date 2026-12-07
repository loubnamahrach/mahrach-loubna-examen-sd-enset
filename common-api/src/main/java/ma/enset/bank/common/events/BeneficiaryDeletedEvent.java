package ma.enset.bank.common.events;


import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class BeneficiaryDeletedEvent extends BaseEvent<String> {


    public BeneficiaryDeletedEvent(String id) {
        super(id);

    }
}
