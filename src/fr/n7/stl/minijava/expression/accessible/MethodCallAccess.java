package fr.n7.stl.minijava.expression.accessible;

import java.util.List;

import fr.n7.stl.minic.ast.expression.Expression;
import fr.n7.stl.minic.ast.expression.accessible.AccessibleExpression;
import fr.n7.stl.minic.ast.instruction.Instruction;
import fr.n7.stl.minic.ast.instruction.declaration.FunctionDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.minijava.ast.type.ClassType;
import fr.n7.stl.minijava.ast.type.declaration.MethodDeclaration;
import fr.n7.stl.minijava.expression.AbstractMethodCall;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.tam.ast.TAMFactory;

public class MethodCallAccess extends AbstractMethodCall<AccessibleExpression> implements AccessibleExpression {

	public MethodCallAccess(AccessibleExpression _target, String _name, List<AccessibleExpression> _arguments) {
		super(_target,_name,_arguments);
	}
	
	public MethodCallAccess(String _name, List<AccessibleExpression> _arguments) {
		super(_name,_arguments);
	}

	@Override
	public Fragment getCode(TAMFactory _factory) {
		Fragment code = _factory.createFragment();
		
		for (AccessibleExpression argument : arguments) {
			code.append(argument.getCode(_factory));
		}
		
		if (target != null) {
			code.append(target.getCode(_factory));
		}
		
		String methodLabel;
		if (this.declaration != null && target != null) {
			Type targetType = target.getType();
			if (targetType instanceof ClassType) {
				ClassType classType = (ClassType) targetType;
				String className = classType.getName();
				methodLabel = "method_" + className + "_" + name;
			} else {
				methodLabel = "method_UnknownClass_" + name;
			}
		} else {
			methodLabel = "method_UnknownClass_" + name;
		}
		
		code.add(_factory.createCall(methodLabel, Register.SB));
		
		return code;
	}
	
}
