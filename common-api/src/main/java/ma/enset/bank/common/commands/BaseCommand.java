package ma.enset.bank.common.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseCommand<T> {
    @TargetAggregateIdentifier
    private T id;
}
