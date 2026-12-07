package lab9.task4;

public sealed interface QueueMessage permits Application, StopSignal {}
