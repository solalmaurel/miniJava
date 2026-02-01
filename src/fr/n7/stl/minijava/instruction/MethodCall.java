package fr.n7.stl.minijava.instruction;

import java.util.Iterator;
import java.util.List;

import fr.n7.stl.minic.ast.expression.accessible.AccessibleExpression;
import fr.n7.stl.minic.ast.instruction.Instruction;
import fr.n7.stl.minic.ast.instruction.declaration.FunctionDeclaration;
import fr.n7.stl.minic.ast.instruction.declaration.ParameterDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.minijava.ast.type.ClassType;
import fr.n7.stl.minijava.ast.type.declaration.ClassDeclaration;
import fr.n7.stl.minijava.ast.type.declaration.MethodDeclaration;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.tam.ast.TAMFactory;

public class MethodCall implements Instruction {
	
	protected AccessibleExpression target;
	
	protected String name;
	
	protected MethodDeclaration method;
	
	protected List<AccessibleExpression> arguments;

	public MethodCall(AccessibleExpression _target, String _name, List<AccessibleExpression> _arguments) {
		this.name = _name;
		this.method = null;
		this.target = _target;
		this.arguments = _arguments;
	}
	
	public MethodCall(String _name, List<AccessibleExpression> _arguments) {
		this( null, _name,_arguments);
	}

	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		boolean result = true;
		
		for (AccessibleExpression arg : arguments) {
			result = result && arg.collectAndPartialResolve(_scope);
		}
		
		if (target != null) {
			result = result && target.collectAndPartialResolve(_scope);
		}
		
		return result;
	}

	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope, FunctionDeclaration _container) {
		return this.collectAndPartialResolve(_scope);
	}

	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		boolean result = true;
		
		for (AccessibleExpression arg : arguments) {
			result = result && arg.completeResolve(_scope);
		}
		
		if (target != null) {
			result = result && target.completeResolve(_scope);
		}
		
		if (result) {
			if (target != null) {
				Type targetType = target.getType();
				if (targetType instanceof ClassType) {
					ClassType classType = (ClassType) targetType;
					String className = classType.getName();
					
					if (_scope.knows(className)) {
						Declaration classDecl = _scope.get(className);
						if (classDecl instanceof ClassDeclaration) {
							ClassDeclaration clazz = (ClassDeclaration) classDecl;

							this.method = clazz.getMethod(this.name);
							if (this.method == null) {
								return false; 
							}
						} else {
							return false; 
						}
					} else {
						return false; 
					}
				} else {
					return false;
				}
			} else {

				if (_scope.knows(this.name)) {
					Declaration methodDecl = _scope.get(this.name);
					if (methodDecl instanceof MethodDeclaration) {
						this.method = (MethodDeclaration) methodDecl;
					} else {
						return false; 
					}
				} else {
					return false; 
				}
			}
		}
		
		return result;
	}

	@Override
	public boolean checkType() {
		if (this.method == null) {
			return false;
		}
		
		List<ParameterDeclaration> parameters = this.method.getParameters();
		if (parameters == null) {
			return this.arguments.isEmpty();
		}
		
		if (parameters.size() != this.arguments.size()) {
			return false;
		}
		
		for (int i = 0; i < parameters.size(); i++) {
			Type paramType = parameters.get(i).getType();
			Type argType = this.arguments.get(i).getType();
			
			if (argType == null || !argType.compatibleWith(paramType)) {
				return false; 
			}
		}
		
		return true;
	}


	@Override
	public int allocateMemory(Register _register, int _offset) {
		return 0;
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
		if (this.method != null && target != null) {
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

	
	@Override
	public String toString() {
		String image = "";
		if (this.target != null) {
			image += target + ".";
		}
		image += this.name;
		image += "( ";
		Iterator<AccessibleExpression> iterator = this.arguments.iterator();
		if (iterator.hasNext()) {
			AccessibleExpression argument = iterator.next();
			image += argument;
			while (iterator.hasNext()) {
				 argument = iterator.next();
				 image += " ," + argument;
			}
		}
		image += ");\n";
		return image;
	}

}
